---
type: synthesis
title: "Przegląd repozytorium core_java_ravcube"
updated: "2026-12-13"
source_count: 5
tags: [repository, Java, Kotlin, Spring]
---

# Przegląd repozytorium `core_java_ravcube`

## Cel repozytorium

To wielomodułowy projekt Gradle z bibliotekami Java i Kotlin. Dostarcza
wielokrotnie używane integracje Spring, wsparcie infrastruktury oraz moduły
ułatwiające testy integracyjne. Główne możliwości to cache, idempotencja,
persistence/JPA, wyszukiwanie, zdarzenia, strumienie SSE, bezpieczeństwo,
service discovery, fault tolerance i logging.

## Główne katalogi

- `lib/` — biblioteki produkcyjne.
- `test/` — współdzielone moduły testowe, w tym konfiguracja Testcontainers.
- `docs/` — publiczne przewodniki Markdown.
- `docs-site/` — konfiguracja i wynikowa strona Docusaurus.
- `scripts/` — skrypty wspierające lokalne zadania, m.in. dokumentację.
- `AGENTS.md` — skrócony punkt wejścia dla agentów; szczegółowe zasady rozwoju
  są w wiki.

## Jak wybierać bibliotekę

Zacznij od [mapy projektu](../../../docs/getting-started/project-map.md),
następnie czytaj przewodnik odpowiedniej biblioteki w
[`docs/libraries/`](../../../docs/libraries/). Zależności i rzeczywistą listę
modułów potwierdzaj w [`settings.gradle.kts`](../../../settings.gradle.kts).
Szczegóły implementacji oraz zachowania sprawdzaj w kodzie i testach danego
modułu.

## Granice bibliotek

Każda biblioteka jest pojedynczym projektem Gradle i publikuje jeden JAR pod
`com.ravcube.jcube:<nazwa>`. Kontrakty, konfiguracje Spring i implementacje
znajdują się w standardowym katalogu źródeł. Szczegóły zależności opisują
[granice bibliotek](../concepts/module-boundaries.md).

## Powiązane strony

- [Licencja JCube](../../../LICENSE) — PolyForm Noncommercial 1.0.0 dla nowych
  wydań. Wcześniejsze wydania MIT zachowują swoje warunki. Metadane publikacji
  ustala [skrypt Gradle](../../../gradle/publication-license.gradle).
- [Katalog modułów](../concepts/module-catalog.md)
- [Granice modułów](../concepts/module-boundaries.md)
- [Strategia testów](../concepts/testing-strategy.md)
- [Rozwój i dokumentacja](../concepts/development-workflow.md)
- [Publiczny indeks dokumentacji](../../../docs/index.md)
