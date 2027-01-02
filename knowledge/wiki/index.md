# Indeks bazy wiedzy

Wiki obejmuje dwa powiązane tematy: wzorzec osobistej bazy wiedzy utrzymywanej
przez LLM oraz repozytorium `jcube`. Strony projektu opierają się
bezpośrednio na aktualnym kodzie i dokumentacji; strony o wzorcu cytują
[zaimportowany tekst źródłowy](sources/llm-maintained-knowledge-bases.md).

## Synteza

- [Wiki utrzymywana przez LLM](synthesis/llm-maintained-knowledge-base.md) —
  główna idea, podział pracy człowieka i agenta oraz zasady budowy.
- [Pytania projektowe do rozstrzygnięcia](synthesis/design-questions.md) —
  wybory zależne od tematu, źródeł, skali i preferowanego nadzoru.
- [Przegląd repozytorium](synthesis/repository-overview.md) — cel projektu,
  obszary odpowiedzialności, licencja i wejścia do dokumentacji.
- [Jak zacząć z JCube](../../docs/index.md) — instalacja, BOM, autokonfiguracja i przewodniki modułów z diagramami przepływu.

## Pojęcia i procesy

- [Trzy warstwy bazy](concepts/three-layer-architecture.md) — źródła, wiki i
  schemat instrukcji.
- [Import źródeł i pochodzenie twierdzeń](concepts/ingestion-and-provenance.md)
  — przepływ pracy, cytowanie, konflikty i niezmienność źródeł.
- [Pytania i kumulowanie wiedzy](concepts/query-and-compounding.md) — synteza
  odpowiedzi oraz zapisywanie wartościowych wyników.
- [Przegląd kondycji wiki](concepts/wiki-health.md) — aktualność, osierocone
  strony, spójność i luki badawcze.
- [Nawigacja i narzędzia](concepts/navigation-and-tools.md) — indeks, dziennik,
  Obsidian, wyszukiwanie i opcjonalne formaty wyjściowe.
- [Katalog modułów](concepts/module-catalog.md) — siedem publikowanych bibliotek i wewnętrzne moduły testowe
  na podstawie Gradle oraz pakietów `com.ravcube.jcube.<nazwa>`.
- [Możliwości bibliotek](concepts/library-capabilities.md) — zakres każdej
  rodziny, historię i cofanie zmian Data, nazwy API Search oraz odnośniki do przewodników.
- [Konfiguracja bibliotek](concepts/library-configuration.md) — zachowanie Data i skanowanie Spring Boot,
  lokalne i zewnętrzne uwierzytelnianie, kontekst żądania, idempotencja, odporność i kolizje transakcji Redis.
- [Szczegóły Event](concepts/event-reference.md) i
  [Stream](concepts/stream-reference.md) — pakiety Stream i Pub/Sub, rejestr SSE i konfiguracja Redis, definicje i trasy Kotlin, fazy transakcji i
  [przewodnik komunikacji Event](../../docs/libraries/event/communication.md).
- [Konfiguracja modułów testowych](concepts/test-module-reference.md) — profile
  i kontenery.
- [Strategia testowania](concepts/testing-strategy.md) — równoległość i
  izolacja tematów Kafka w testach Event.
- [Granice i zależności bibliotek](concepts/module-boundaries.md) — publikacja
  pojedynczych JAR, zakresy zależności i granice infrastruktury.
- [Zasady rozwoju repozytorium](concepts/repository-engineering-rules.md) —
  szczegółowe reguły inżynieryjne przeniesione z głównego `AGENTS.md`.
- [Testowanie i test-support](concepts/testing-strategy.md) — granice i
  równoległość testów, typy Java, serwisy Data, Testcontainers i moduły `test:*`.
- [Rozwój i dokumentacja](concepts/development-workflow.md) — języki, Gradle,
  budowanie dokumentacji przez Podman remote, tagowanie po scaleniu do i z gałęzi release,
  limity workerów, wydania Latest i Pre-release oraz domena dokumentacji,
  GitHub Packages i Maven Central.
- [BOM i zgodność ze Springiem](concepts/spring-compatibility.md) — publikacja
  wersji JCube, odznaka Maven, zgodność Boot, Hibernate i integracje.
- [Granica Stream, Redis i SSE](concepts/stream-event-boundary.md) — refresh
  między instancjami, Redis Pub/Sub i dostarczanie SSE.
- [Trwała publikacja Event](concepts/event-outbox.md) — transakcyjny outbox
  PostgreSQL, konfiguracja nazw JPA, rejestracja Debezium i recovery.

## Źródło wzorca LLM

- [Wzorzec osobistej bazy wiedzy utrzymywanej przez LLM](sources/llm-maintained-knowledge-bases.md)
  — streszczenie, tezy i ograniczenia tekstu wejściowego.

## Dziennik

- [Historia zmian bazy](log.md)
