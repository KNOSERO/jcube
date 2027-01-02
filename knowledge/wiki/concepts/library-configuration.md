---
type: concept
title: "Konfiguracja i zachowanie bibliotek"
updated: "2026-12-16"
tags: [libraries, configuration]
---

# Konfiguracja i zachowanie bibliotek

Publiczne przewodniki pokazują instalację i pierwsze użycie. Poniżej opisano
szczegóły potrzebne przy analizie działania i zmianach bibliotek. Wartości
domyślne można sprawdzić w plikach `application-*.yml` i konfiguracjach Spring
w katalogach źródłowych.

Biblioteki rejestrują konfiguracje przez `AutoConfiguration.imports`. Cache i Logger
działają po dodaniu zależności. Search wymaga profilu `elasticsearch`, Pub/Sub
profilu `redis`, a Stream profili `stream,redis` oraz Logger. Event wymaga
Logger i Spring Kafka. Outbox włącza ustawienie `ravcube.event.outbox.connect.url`
oraz zależności Data i Logger. Security w aplikacji servletowej aktywuje łańcuch
przy konfiguracji JWT, własnym `JwtDecoder`, lokalnym logowaniu lub introspekcji
tokenów opaque. Data wymaga źródła danych i
klas stosu JPA, Envers, QueryDSL i Blaze. Szczegóły zależności podają przewodniki w `docs/libraries/`.

## Cache i Pub/Sub

[Cache](../../../lib/cache) udostępnia `CacheStore` z operacjami get, put,
putIfAbsent, replace i delete. Bez profilu `redis` używa pamięci procesu.
Redis serializuje wartości przez mechanizm JDK, a replace sprawdza poprzednią
wartość w transakcji Redis. Odrzucona transakcja `WATCH`/`EXEC` zwraca `false`,
więc wywołujący może ponowić zmianę po odczytaniu aktualnej wartości. TTL jest
przekazywany jako `Duration`.
[Test kolizji](../../../lib/cache/src/test/java/com/ravcube/jcube/cache/RedisCacheStoreTest.java)
sprawdza zmianę klucza podczas transakcji.
Konfiguracja połączenia korzysta z `spring.data.redis.*` i ustawień
`ravcube.redis.*`.

[Pub/Sub](../../../lib/stream/src/main/java/com/ravcube/jcube/pubsub) przekazuje tekst aktywnym subskrybentom.
`MessageHandler.channel()` wskazuje kanał, a `onMessage` odbiera tekst.
Redis nie przechowuje wiadomości dla rozłączonych odbiorców.
Publiczny [przewodnik konfiguracji](../../../docs/libraries/stream/configuration.md)
zawiera wspólny przykład YAML dla Stream i Pub/Sub.

## Idempotency

[Idempotency](../../../lib/security/src/main/java/com/ravcube/jcube/idempotency) wybiera magazyn oparty na `CacheStore`,
gdy bean jest dostępny. W przeciwnym razie używa magazynu w pamięci.
`ravcube.idempotency.key-prefix` zmienia prefiks kluczy. Powtórzenie z inną
treścią jest odrzucane na podstawie odcisku żądania. Dla wielu instancji
potrzebny jest współdzielony magazyn.

## Data i Search

[Data](../../../lib/data) łączy Spring Data JPA, QueryDSL i Blaze Entity Views.
[`DataAutoConfiguration`](../../../lib/data/src/main/java/com/ravcube/jcube/data/config/DataAutoConfiguration.java)
jest główną autokonfiguracją Spring Boot i importuje
[`BlazeConfig`](../../../lib/data/src/main/java/com/ravcube/jcube/data/config/BlazeConfig.java).
[Rejestrator](../../../lib/data/src/main/java/com/ravcube/jcube/data/config/DataScanningRegistrar.java)
domyślnie skanuje pakiety autokonfiguracji aplikacji. Właściwość
`ravcube.data.base-packages` pozwala dodać kolejne pakiety. Klasy Q generuje procesor
QueryDSL w projekcie konsumenta podczas kompilacji.
[`build.gradle.kts` Data](../../../lib/data/build.gradle.kts) dostarcza wymagany
stos JPA, Envers, QueryDSL i Blaze podczas działania aplikacji. Aplikacja dodaje
typy używane w swoim kodzie i procesor zgodnie z [przewodnikiem Data](../../../docs/libraries/data.md). Envers udostępnia
`@Audited`, a Jakarta Persistence udostępnia `@OneToMany`, `@ManyToOne`
i `CascadeType`.
`GenericService` udostępnia wyszukiwanie, stronicowanie, zapis i usuwanie.
Widoki można przekazać jako klasę wyniku do `findAll`.

[Search](../../../lib/search) udostępnia `SearchService`, repozytoria i DSL
`Query`. Profil `elasticsearch` włącza konfigurację repozytoriów.
Ustaw `ravcube.search.uris`, dane dostępu oraz opcjonalnie
`ravcube.search.connection-timeout`, `ravcube.search.socket-timeout` i
`ravcube.search.base-packages`. Predykaty obsługują m.in. term, match, zakresy
oraz zagnieżdżone pola.

## Security

[Security](../../../lib/security) udostępnia po imporcie `SecurityConfiguration`
łańcuch JWT. Adres wystawcy ustawia aplikacja przez
`spring.security.oauth2.resourceserver.jwt.issuer-uri`. `SecurityContext` jest
beanem `@RequestScope` i odczytuje uwierzytelnienie przy pierwszym użyciu.
Aplikacja wstrzykuje go przez konstruktor. Kontekst nie przechowuje stanu we
własnym ThreadLocal.

Lokalne logowanie można włączyć przez `ravcube.security.local.enabled`.
[Adapter lokalny](../../../lib/security/src/main/java/com/ravcube/jcube/security/local)
korzysta z `UserDetailsService`, `PasswordEncoder` i podpisuje JWT HS256.
Dla zewnętrznych JWT Spring używa `JwtDecoder`. Introspekcja tokenów opaque
jest dostępna po ustawieniu `ravcube.security.opaque.enabled`.
[Przewodnik Security](../../../docs/libraries/security.md) opisuje konfigurację
oraz wybór jednego trybu walidacji.

## Odporność i logowanie

[Odporność](../../../lib/security/src/main/resources/application-fault-tolerance.yml) ustawia wartości domyślne
Resilience4j i integrację OpenFeign. Profil `fault-tolerance` udostępnia progi
pod `ravcube.fault-tolerance.circuitbreaker.*`, m.in. rozmiar okna,
minimalną liczbę wywołań, próg błędów i czas otwarcia.

[Logger](../../../lib/logger) udostępnia `LoggerFactory` i `Logger`. `LoggerConfiguration` rejestruje adapter Spring Commons Logging.
Moduły korzystające z kontraktu nie muszą wybierać adaptera.

Przepływ transakcji, ustawienia Kafka Connect, odzyskiwanie prób i ograniczenia
opisują [Event](event-reference.md) i [Outbox](event-outbox.md).
Powiadomienia SSE, limity i kanały Redis opisują [Stream](stream-reference.md)
oraz [granica Stream/Event](stream-event-boundary.md).

Konfigurację kontenerów opisuje [katalog testowy](test-module-reference.md).
