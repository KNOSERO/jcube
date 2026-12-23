---
type: concept
title: "Granice i zależności modułów"
updated: "2026-12-13"
source_count: 2
tags: [architecture, modules, dependencies]
---

# Granice i zależności modułów

## Właścicielstwo warstw

- **`common`** — stabilne, neutralne kontrakty publiczne. W obrębie biblioteki
  nie zależy od `core` ani `api`; nie zawiera implementacji Spring, Kafka,
  HTTP, persistence lub innego transportu.
- **`api`** — publiczna fasada kontraktów i konfiguracji kompozycyjnej. Eksportuje
  własne `common` i może zależeć przez `compileOnly` od własnego `core`.
- **`core`** — implementacja i adaptery techniczne. Zależy przez
  `compileOnly` od własnego `common`; nie zależy od własnego `api`.
  Zależności między rodzinami prowadzą przez publiczne moduły `api` jako
  `compileOnly`. Obce `core` są dozwolone w testach. Data używa własnego `api`
  przez `compileOnly` z `core`, aby implementować publiczny kontrakt repozytorium.
  Kierunek: `api -> core`, `api -> common`, `core -> common`.

Cache, Pub/Sub, Event, Stream, Logger i Search używają trzech warstw. Moduł
`api` udostępnia kontrakt, a konsument dodaje potrzebne `core`. Moduły `core` wewnątrz
innych rodzin korzystają z `api` zależności zewnętrznych. Security i Eureka
mają osobne rodziny `api` i `core`.

## Zasady przy zmianie biblioteki

1. Zapisz krótko role `common`, `core`, `api` dla zmienianej rodziny (albo
   zaznacz, że dana rodzina nie ma wszystkich warstw).
2. Przed przeniesieniem typu publicznego wyszukaj importy produkcyjne i testowe.
3. Rozstrzygnij, czy typ jest kontraktem, implementacją, konfiguracją czy
   publicznym punktem rozszerzeń.
4. Zaktualizuj zależności Gradle przed kodem produkcyjnym; `api` zależy od
   własnego `core` przez `compileOnly`, a `core` nie zależy od własnego `api`.
5. Dodaj test granicy konsumenta w `api`, zależny tylko od modułu publicznego.
6. Uruchom `:lib:verifyLibraryStructure` przed testami modułów.

## Rozdzielenie dziedziny i infrastruktury

Reguły biznesowe należą do domeny, a HTTP, Kafka, SSE, Redis, JPA, Keycloak i
Eureka do adapterów. Kontroler i adapter tłumaczą wejście, a następnie
delegują. Biblioteki mają małe publiczne API; unikaj dublowania współdzielonych
kontraktów i przenikania frameworków do warstw neutralnych.

## Logging jako przykład granicy

Współdzielone biblioteki korzystają z `lib:logger:common`; implementacja należy
do `lib:logger:core`. API zależy od core przez `compileOnly`.
Nie importuj
bezpośrednio SLF4J, Logback ani Commons Logging do kodu domenowego i bibliotek
reusable. Loguj kontekst techniczny i błędy, bez payloadów, tokenów i nagłówków
autoryzacyjnych.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Event](../../../docs/libraries/event.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)
