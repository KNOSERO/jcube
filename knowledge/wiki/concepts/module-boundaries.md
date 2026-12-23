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
  klasy własnego `common` w swoim JAR i pobiera `core` przez `implementation` lub `api`.
- **`core`** — implementacja i adaptery techniczne. Zależy od własnego `common`
  przez `compileOnly`. Klasy common dostarcza w czasie wykonania API. Zależności od obcych API
  są przechodnie w czasie wykonania. Obce moduły `core` są używane w testach.

Moduły `lib:*:common` nie mają własnej publikacji ani wpisu w BOM. Ich źródła
są kompilowane w module API przez konfigurację w [lib](../../../lib/build.gradle.kts).

Gdy publiczne klasy dziedziczą po typach z `core`, moduł fasady używa
`api(core)`. Dotyczy to Data i Event. Pozostałe fasady używają
`implementation(core)`. Aplikacja deklaruje moduł `api` używanej rodziny
i dodatkowe API, których typy bezpośrednio importuje. Zależności zewnętrzne
są publikowane zgodnie z deklaracjami Gradle.

## Zasady przy zmianie biblioteki

1. Zapisz krótko role `common`, `core`, `api` dla zmienianej rodziny (albo
   zaznacz, że dana rodzina nie ma wszystkich warstw).
2. Przed przeniesieniem typu publicznego wyszukaj importy produkcyjne i testowe.
3. Rozstrzygnij, czy typ jest kontraktem, implementacją, konfiguracją czy
   publicznym punktem rozszerzeń.
4. Zaktualizuj zależności Gradle przed kodem produkcyjnym; `api` zależy od
   własnego `core` przez `implementation` lub `api`. Unikaj cykli między modułami.
5. Dodaj test granicy konsumenta w `api`, zależny tylko od modułu publicznego.
6. Uruchom `:lib:verifyLibraryStructure` przed testami modułów.

## Rozdzielenie dziedziny i infrastruktury

Reguły biznesowe należą do domeny, a HTTP, Kafka, SSE, Redis, JPA, Keycloak i
Eureka do adapterów. Kontroler i adapter tłumaczą wejście, a następnie
delegują. Biblioteki mają małe publiczne API; unikaj dublowania współdzielonych
kontraktów i przenikania frameworków do warstw neutralnych.

## Logging jako przykład granicy

Współdzielone biblioteki korzystają z `lib:logger:common`; implementacja należy
do `lib:logger:core`. API pobiera core przez `implementation`.
Nie importuj
bezpośrednio SLF4J, Logback ani Commons Logging do kodu domenowego i bibliotek
reusable. Loguj kontekst techniczny i błędy, bez payloadów, tokenów i nagłówków
autoryzacyjnych.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Event](../../../docs/libraries/event.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)
