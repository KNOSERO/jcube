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

| Rodzina / moduł | Rola |
| --- | --- |
| `lib:cache:common` | Neutralny kontrakt przechowywania w cache. |
| `lib:cache:api` | Kontrakty Cache bez implementacji. |
| `lib:cache:core` | Implementacje pamięciowe i Redis; korzysta z common. |
| `lib:pubsub:common` | Neutralne kontrakty publishera i handlera wiadomości. |
| `lib:pubsub:api` | Fasada Pub/Sub dołączająca implementację Redis. |
| `lib:pubsub:core` | Adapter Redis Pub/Sub dla publikacji i subskrypcji. |
| `lib:idempotency:core` | Idempotencja żądań Spring MVC. |
| `lib:data:common` | Neutralny kontrakt encji `EntityClass`. |
| `lib:data:api` | Repozytoria, serwis bazowy i konfiguracja Blaze dla aplikacji. |
| `lib:data:core` | Fabryka repozytoriów i obsługa zapytań Blaze. |
| `lib:search:common` | Neutralne kontrakty zapytań wyszukiwania. |
| `lib:search:api` | Publiczne kontrakty zapytań i repozytorium wyszukiwania. |
| `lib:search:core` | Implementacja repozytorium Elasticsearch i konfiguracja Spring. |
| `lib:event:common` | Neutralne kontrakty zdarzeń i writer outbox. |
| `lib:event:api` | Fasada oraz publiczne klasy `Default...Publisher` i `Default...Listener`. |
| `lib:event:core` | Routing, adaptery i abstrakcyjne bazy publisherów używane przez API. |
| `lib:outbox:api` | Konfiguracja fasady PostgreSQL outbox. |
| `lib:outbox:core` | Encje i repozytoria JPA oraz recovery dla Debezium CDC; korzysta z `lib:data`. |
| `lib:stream:common` | Neutralny kontrakt powiadomienia o odświeżeniu i port publikacji. |
| `lib:stream:api` | Fasada Stream dołączająca implementację. |
| `lib:stream:core` | SSE, HTTP, Redis Pub/Sub i subskrypcje. |
| `lib:security:common` | Neutralny kontrakt SecurityContext. |
| `lib:security:api` | Kontrakt klienta Keycloak. |
| `lib:security:core` | SecurityContext i integracja Spring Security/Keycloak. |
| `lib:eureka:api` | Publiczne kontrakty i typy klienta Eureka. |
| `lib:eureka:core` | Integracja Eureka. |
| `lib:fault-tolerance:core` | Domyślna konfiguracja CircuitBreaker/Resilience4j. |
| `lib:logger:common` | Neutralne kontrakty `Logger` i `LoggerFactory`. |
| `lib:logger:api` | Kontrakty Logger bez implementacji. |
| `lib:logger:core` | Implementacja Spring Commons Logging; korzysta z common. |

`cache`, `pubsub`, `event`, `logger`, `stream`, `data`, `search` i `security` mają warstwy
`api/common/core`. Źródła common są publikowane w JAR API. Fasady pobierają własne core przechodnio.
`outbox` ma API i core, a kontrakt writer’a znajduje się w event:common. Data i Event
eksportują core także na ścieżkę kompilacji ze względu na publiczne typy.
`eureka` ma dwa moduły API/core. `idempotency:core`
i `fault-tolerance:core` są jednomodułowe. Szczegóły konfiguracji znajdziesz
w przewodniku danej rodziny.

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
