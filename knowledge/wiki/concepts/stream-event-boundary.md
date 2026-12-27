---
type: concept
title: "Granica Stream, Redis i SSE"
updated: "2026-12-13"
source_count: 3
tags: [stream, Redis, Pub/Sub, SSE]
---

# Granica Stream, Redis i SSE

Stream rozsyła lekkie sygnały o zmianie zasobu przez Redis Pub/Sub. Każda
instancja subskrybuje wspólny kanał usługi i przekazuje sygnał do własnych
połączeń SSE. Redis służy tu jako transport wiadomości, nie magazyn `CacheStore`.

## Odpowiedzialność pakietów

- Stream — kontrakty odświeżenia, HTTP/SSE, subskrypcje, routing i limity.
- Pakiet `com.ravcube.jcube.lib.pubsub` w module Stream — kontrakty publikowania i obsługi wiadomości oraz adapter Redis.
- Cache — kontrakt `CacheStore` i implementacje pamięciowa oraz Redis.
- Event — osobny mechanizm zdarzeń. Stream nie używa go do refreshy SSE.

Aplikacja importuje `StreamConfiguration` i `LoggerConfiguration`.
Stream nie używa Event do transportu refreshy SSE.

## Przepływ od zmiany do klienta

```mermaid
sequenceDiagram
  participant HTTP as HTTP/API
  participant TX as Transakcja Spring
  participant B as Publisher
  participant R as Redis Pub/Sub
  participant P as Pod serwisu
  participant SSE as Lokalny registry SSE
  participant C as Klient SSE
  HTTP->>TX: zapis zmiany i refresh
  TX-->>B: publikacja po AFTER_COMMIT
  B->>R: publish(channel, payload)
  R-->>P: broadcast do wszystkich podów usługi
  P->>SSE: dopasuj resourceName, resourceId, version
  SSE-->>C: powiadomienie o odświeżeniu
```

Refresh jest usługowym powiadomieniem, nie historią ani kopią stanu. Pub/Sub nie
buforuje wiadomości dla niedostępnego subskrybenta. Klient pobiera aktualny stan
przez REST po reconnect.

## Zachowanie Stream istotne dla integracji

- Nie wysyła initial snapshotu.
- Liczba ID w subskrypcji i liczba połączeń mają lokalne limity.
- Wiadomość jest tylko wskazówką do pobrania aktualnego stanu, nie historią zmian.
- Wszystkie pody usługi używają kanału `ravcube:stream:refresh:<service-name>`.
- Publikacja po commit jest best-effort; po reconnect klient odczytuje REST.
- Test integracyjny obejmuje HTTP, prawdziwą granicę transakcji, Redis Testcontainer,
  listener i klienta SSE; testy jednostkowe nie obejmują tych adapterów.

Kod Stream jest podzielony tematycznie na `domain` (modele Kotlin),
`web` (HTTP) oraz pakiety `config`, `pubsub` i `sse`. Nie ma osobnych warstw
`infrastructure` ani `application`: kontroler i adapter Pub/Sub delegują
bezpośrednio do registry, bo nie ma przypadku użycia wymagającego orkiestracji.
Modele domenowe nie zależą od Springa.

## Źródła

- [Stream](../../../docs/libraries/stream.md)
- [Zgłaszanie odświeżenia](../../../docs/libraries/stream/refresh.md)
- [Event](../../../docs/libraries/event.md)
- [Granice modułów](module-boundaries.md)
- [Zasady Stream/Event](repository-engineering-rules.md)
