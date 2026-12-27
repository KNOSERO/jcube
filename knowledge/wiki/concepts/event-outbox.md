---
type: concept
title: "Trwała publikacja Event przez PostgreSQL outbox"
updated: "2026-12-15"
source_count: 1
tags: [event, Kafka, PostgreSQL, Debezium, outbox]
---

# Trwała publikacja Event przez PostgreSQL outbox

Biblioteka `lib:event` udostępnia implementację `EventOutboxWriter` w pakiecie
`com.ravcube.jcube.lib.outbox`, równoległym do `com.ravcube.jcube.lib.event`, po imporcie
[EventOutboxConfiguration](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/EventOutboxConfiguration.java). Konfiguracja rejestruje adaptery zapisu, connectora i integracji JPA. Writer obsługuje również harmonogram recovery. Event wybiera ją dla zdarzeń z `@Event(topic = "...", type = EventType.OUTBOX)`.
Aplikacja publikuje przez istniejący `EventPublisher`. Zdarzenia commitowe
zapisują się w outboxie w transakcji biznesowej. Kafka Connect z Debezium Outbox
Event Router SMT czyta zatwierdzone inserty z PostgreSQL WAL i publikuje je do
Kafka.

## Przebieg i gwarancje

Wewnętrzny model `OutboxMessage` przechowuje temat, klucz, typ, treść i źródło
wiadomości. Fabryka Kotlin wyznacza temat i typ zdarzenia oraz sprawdza klucz.
`TrustedEventPackages` sprawdza typ zdarzenia przed serializacją JSON w adapterze Java.
Prywatna metoda `finish` w `OutboxAttemptEntity` pozwala zakończyć próbę tylko ze stanu
`PENDING`. Metody encji wybierają wartości enuma Java
`COMMITTED`, `ROLLED_BACK` i `ABORTED`. Kolejna zmiana stanu jest odrzucana.
Lombok generuje gettery oraz chronione konstruktory bezargumentowe encji.
W `OutboxEventEntity` generuje również setter identyfikatora.
Zależność jest używana podczas kompilacji modułu `lib:event`.

- Zdarzenie wymaga adnotacji `@Event` i aktywnej transakcji. Fabryka wybiera
  adapter Outbox na podstawie typu zdarzenia.
- Publisher commitowy zapisuje wiadomość w tej samej transakcji co zmiana
  biznesowa. Rollback tej transakcji usuwa oba zapisy.
- Publisher rollbackowy utrwala osobną próbę przed końcem bieżącej transakcji.
  Commit zamyka próbę bez wysyłki; rollback tworzy w nowej transakcji wpis do
  outbox. Recovery obsługuje awarię procesu przed callbackiem rollbacku.
  Niezależna transakcja wymaga dodatkowego połączenia w puli.
- Wiele zdarzeń można przekazać przez `EventPublisher.publish(List)`;
  adnotacja każdego typu określa jego fazę.
- Dostarczanie Kafka jest co najmniej raz. Konsument deduplikuje po nagłówku
  `id`; Connector może wznowić od zapisanego offsetu po awarii.

Debezium zmniejsza kod biblioteki, bo usuwa polling, leasing, retry i własne
wysyłanie przez `KafkaTemplate`. Wymaga jednak Kafka Connect, PostgreSQL logical
decoding, slotu replikacji i monitorowania zatrzymywanego przez slot WAL.
Outbox rejestruje konfigurację Connectora przez REST Kafka Connect po starcie
Spring Boot. Istniejącą zgodną konfigurację pozostawia bez zmian.
Rejestracja działa w osobnym zadaniu i ponawia próbę co 30 sekund po błędzie.
[Konfiguracja JPA](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/OutboxJpaConfiguration.java)
ustawia strategię nazw raz podczas tworzenia procesora beanów. Strategia odczytuje
schemat i nazwy tabel z `OutboxTables`; pozostałe nazwy obsługuje Hibernate.
Rejestrator pakietu encji rozpoznaje wariant Spring Boot 3 lub 4.

Tabela outbox i terminalne próby wymagają retencji operacyjnej. Stare wpisy
można usuwać po okresie retencji dopasowanym do przestoju Connectora i jego
offsetów.

## Integracja

Dodaj `implementation(project(":lib:event"))`, zaimportuj
`EventOutboxConfiguration` i skonfiguruj jawne
`ravcube.event.outbox.trusted-event-packages`. Encje JPA outboxa są skanowane
przez konfigurację biblioteki, a repozytoria używają `lib:data`. Skonfiguruj
`ravcube.event.outbox.schema`, `event-table` i `attempt-table`, jeśli chcesz
zmienić domyślne `public.ravcube_event_outbox` i
`public.ravcube_event_outbox_attempt`. Ustawienia nazw są identyfikatorami
PostgreSQL z małych liter, cyfr i `_`. Skonfiguruj zarządzanie schematem JPA dla
encji; repozytorium biznesowe i outbox muszą korzystać z tej samej bazy i
menedżera transakcji. Recovery domyślnie działa co 30 sekund i wybiera próby
starsze niż 120 sekund; kontrolują to `recovery-interval-ms` i
`recovery-stale-after-seconds`.

Ustaw `ravcube.event.outbox.connect.url`, `name`, `database-host`,
`database-name`, `database-user` i `database-password`. `database-port` domyślnie
wynosi 5432. Opcjonalne `username` i `password` służą do HTTP Basic w Kafka
Connect. Adres bazy musi być osiągalny z Connect. Nazwa connectora jest wspólna
dla replik obsługujących tę samą tabelę i unikalna w klastrze Connect. Z niej
powstają nazwy slotu i publikacji. Rejestracja ponawia nieudane próby w tle
co 30 sekund. Aplikacja może zapisywać zdarzenia podczas niedostępności Connect.
Stan zadania connectora wymaga monitorowania w Kafka Connect.

Blokada `PESSIMISTIC_WRITE` próby rollbacku jest blokadą wiersza PostgreSQL,
więc współdziała między mikroserwisami podłączonymi do tej samej bazy i tej
samej tabeli. Zwykły odczyt nie blokuje; Debezium czyta tabelę zdarzeń z WAL.
Mikroserwis współdzielący recovery musi ustawić te same `schema` i
`attempt-table`.

## Zweryfikowane scenariusze

Testy integracyjne Event API dla publisherów outboxa uruchamiają PostgreSQL,
Kafka i Kafka Connect z Debezium przez Testcontainers i sprawdzają
commit, rollback batcha razem ze zmianą biznesową, trwałą próbę rollbacku,
odzyskanie osieroconej próby, brak duplikatu przy kolejnym recovery oraz
pominięcie próby zablokowanej przez inną transakcję. Testy Event API nadal
sprawdzają bezpośrednią ścieżkę Kafka. Testy outboxa używają tego samego
`KafkaDomainEvent` i sprawdzają zgodność topiców `kafka.event.commit` oraz
`kafka.event.rollback` ze starą ścieżką, wiersz w formacie Debezium Outbox Event
Router oraz odbiór wiadomości z Kafki po przejściu przez connector. Asercje
obejmują klucz, payload i nagłówki typu oraz źródła. Testy przekazują adres Connect w konfiguracji, a connector rejestruje kod
outboxa. PostgreSQL i Kafka
startują przez standardowe profile `test-postgresql` i `test-kafka`, wraz z profilami
aplikacji `postgresql` i `kafka`. Aplikacja testowa uruchamia jedynie usługę Connect.

Zdarzenia deklarują `@Event(topic = "...", type = EventType.OUTBOX)` z fazą `COMMIT` lub
`ROLLBACK`. Odbiorcy rejestrują beany `EventListener<E>`.

## Źródła

- [Przewodnik Event](../../../docs/libraries/event.md)
- [Konfiguracja Event](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventConfiguration.java)
- [Konfiguracja i adaptery Outbox](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/EventOutboxConfiguration.java)
- [Writer](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/JpaEventOutboxWriter.java)
- [Rejestracja Debezium](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/OutboxConnectorRegistrar.java)
- [Integracja JPA](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/OutboxJpaConfiguration.java)
- [Model wiadomości](../../../lib/event/src/main/kotlin/com/ravcube/jcube/lib/outbox/OutboxMessage.kt)
- [Zaufane pakiety](../../../lib/event/src/main/kotlin/com/ravcube/jcube/lib/outbox/TrustedEventPackages.kt)
- [Encja próby](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/OutboxAttemptEntity.java)
- [Encja zdarzenia](../../../lib/event/src/main/java/com/ravcube/jcube/lib/outbox/OutboxEventEntity.java)
- [Debezium Outbox Event Router](https://debezium.io/documentation/reference/transformations/outbox-event-router.html)
- [Debezium PostgreSQL Connector](https://debezium.io/documentation/reference/stable/connectors/postgresql.html)
