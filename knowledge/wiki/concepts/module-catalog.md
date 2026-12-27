---
type: concept
title: "Katalog modułów repozytorium"
updated: "2026-12-13"
source_count: 4
tags: [modules, Gradle]
---

# Katalog modułów repozytorium

Poniższa lista pochodzi z `settings.gradle.kts`; opisy obowiązków wynikają z
mapy projektu i publicznych przewodników. Gdy przewodnik i konfiguracja Gradle
się różnią, potwierdź stan w kodzie builda oraz module.

## Biblioteki produkcyjne

| Projekt / artefakt | Zastosowanie |
| --- | --- |
| `lib:cache` / `com.ravcube.jcube:cache` | Cache lokalny i Redis |
| `lib:data` / `com.ravcube.jcube:data` | Repozytoria JPA, QueryDSL i Blaze |
| `lib:eureka` / `com.ravcube.jcube:eureka` | Rejestracja i odkrywanie usług |
| `lib:event` / `com.ravcube.jcube:event` | Zdarzenia lokalne, Kafka i trwała publikacja Outbox |
| `lib:logger` / `com.ravcube.jcube:logger` | Kontrakty i adapter logowania |
| `lib:search` / `com.ravcube.jcube:search` | Repozytoria i zapytania Elasticsearch |
| `lib:security` / `com.ravcube.jcube:security` | Spring Security, JWT, idempotencja i circuit breaker |
| `lib:stream` / `com.ravcube.jcube:stream` | Subskrypcje SSE i pakiet Pub/Sub Redis |

Każda biblioteka ma jeden projekt Gradle i jeden publikowany JAR.

## Współdzielone moduły testowe

| Moduł | Zastosowanie |
| --- | --- |
| `test:common` | Wspólna infrastruktura kontenerów i rejestracja właściwości. |
| `test:awaitility` | Oczekiwanie na obserwowalne warunki asynchroniczne. |
| `test:redis` | Prawdziwy Redis. |
| `test:kafka` | Prawdziwy broker Kafka. |
| `test:postgresql` | Prawdziwy PostgreSQL. |
| `test:elasticsearch` | Prawdziwy Elasticsearch. |
| `test:keycloak` | Prawdziwy Keycloak. |
| `test:eureka` | Prawdziwa rejestracja i discovery Eureka. |

## Źródła

- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Indeks przewodników bibliotek](../../../docs/index.md)
- [Indeks modułów testowych](../../../docs/test-modules/index.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)
