---
type: concept
title: "Szczegóły biblioteki Event"
updated: "2026-12-24"
tags: [event, reference]
---

# Event

[EventConfiguration](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventConfiguration.java)
rejestruje [EventPublisher](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventPublisher.java)
w głównym pakiecie `com.ravcube.jcube.lib.event`. Reguły definicji zdarzenia opisuje
[EventDefinition i EventRoutes](../../../lib/event/src/main/kotlin/com/ravcube/jcube/lib/event/EventDefinition.kt).
Definicja sprawdza adnotację. Rejestr tras przechowuje uporządkowanych
listenerów, wykrywa konflikty tematów i sprawdza typ odebranego zdarzenia. Routing Spring, transakcje i transporty
obsługuje prywatna klasa w EventConfiguration. Routing jest inicjalizowany
raz przez SingletonSupplier Springa.
[Adnotacja Event](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/Event.java)
określa temat, transport i fazę. Klient implementuje
[EventListener](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventListener.java)
dla konkretnego typu zdarzenia.

## Routing

[EventType](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventType.java)
wybiera obsługę publikacji `DEFAULT`, `KAFKA` lub `OUTBOX`.
[EventPhase](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventPhase.java)
określa fazę zdarzenia i dopasowuje status zakończenia transakcji.
[EventSource](../../../lib/event/src/main/java/com/ravcube/jcube/lib/event/EventSource.java)
przechowuje fazę, rodzaj transportu i format tematu.
Domyślną
fazą jest `COMMIT`. Publikacja wymaga aktywnej transakcji. Lokalna obsługa i
bezpośrednia wysyłka Kafka następują po zakończeniu odpowiedniej fazy.
Outbox zapisuje wpis commitowy w transakcji biznesowej i utrwala próbę dla
rollbacku. Szczegóły zawiera [opis Outbox](event-outbox.md).

Wiele listenerów może obsługiwać ten sam dokładny typ. Typ jest rozpoznawany
przez `EventListener.of` lub z generycznej implementacji w Springu. Przy profilu `kafka`
konfiguracja tworzy konsumenta tematów zarejestrowanych listenerów. Stan
konsumenta pochodzi z kontenera Spring Kafka. Bez tematów konsument jest
zatrzymany. Dla Kafka
i Outbox tematy mają sufiksy `.commit` lub `.rollback`. Dwa różne typy nie mogą
używać tego samego pełnego tematu w jednym odbiorcy.

## Przewodniki

- [Instalacja i pierwsze użycie](../../../docs/libraries/event.md)
- [Przepływ komunikacji](../../../docs/libraries/event/communication.md)
- [Konfiguracja Outbox](../../../docs/libraries/outbox.md)
