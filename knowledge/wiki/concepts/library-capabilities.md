---
type: concept
title: "Możliwości bibliotek"
updated: "2026-12-13"
source_count: 11
tags: [libraries, capabilities]
---

# Możliwości bibliotek

To katalog orientacyjny. [Szczegóły konfiguracji](library-configuration.md)
i opisy przepływów znajdują się w bazie wiedzy. Publiczne przewodniki pokazują
instalację i pierwsze użycie.

| Rodzina | Co udostępnia | Przewodnik |
| --- | --- | --- |
| Cache | `CacheStore`; pamięć lokalna bez profilu `redis`, Redis-backed store z profilem `redis`; typed get, TTL i compare-and-replace. | [Cache](../../../docs/libraries/cache.md) |
| Pub/Sub | Pakiet Stream udostępnia kontrakty publikacji i odbioru wiadomości oraz adapter Redis. | [Pub/Sub](../../../docs/libraries/pubsub.md) |
| Idempotency | Ochrona endpointu komend przed retry duplikującym tę samą operację; może korzystać z `CacheStore`. | [Idempotency](../../../docs/libraries/idempotency.md) |
| Data | Ogólne wzorce JPA, QueryDSL, Spring Data i Blaze Entity Views. [BaseEntity](../../../lib/data/src/main/java/com/ravcube/jcube/data/entity/BaseEntity.java) przechowuje metadane audytu. Klasy [VersionedEntity](../../../lib/data/src/main/java/com/ravcube/jcube/data/entity/VersionedEntity.java), [SoftDeleteEntity](../../../lib/data/src/main/java/com/ravcube/jcube/data/entity/SoftDeleteEntity.java) i [SoftVersionedEntity](../../../lib/data/src/main/java/com/ravcube/jcube/data/entity/SoftVersionedEntity.java) dodają wersję lub natywne usuwanie Hibernate `@SoftDelete`. `@Audited` włącza historię Envers na encji. | [Data](../../../docs/libraries/data.md) |
| Search | Abstrakcje i usługi Elasticsearch; predicates dla exact, text, range, nested oraz kompozycji boolean. | [Search](../../../docs/libraries/search.md) |
| Event | Typowane zdarzenia lokalne, Kafka i Outbox PostgreSQL, routing i listenery po commit albo rollback transakcji. | [Event](../../../docs/libraries/event.md) |
| Stream | Subskrypcje SSE i powiadomienia o odświeżeniu zasobu, rozsyłane między podami przez Redis Pub/Sub. | [Stream](../../../docs/libraries/stream.md) |
| Security | `SecurityContext`, JWT, idempotencja HTTP i circuit breaker. | [Security](../../../docs/libraries/security.md) |
| Eureka | Rejestracja i odkrywanie usług przez Spring Cloud Netflix Eureka. | [Eureka](../../../docs/libraries/eureka.md) |
| Fault Tolerance | Domyślna integracja CircuitBreaker/Resilience4j dla downstream calls i OpenFeign. | [Fault Tolerance](../../../docs/libraries/fault-tolerance.md) |
| Logger | Neutralne kontrakty logowania oraz domyślna implementacja przez Spring Commons Logging. | [Logger](../../../docs/libraries/logger.md) |

Repozytorium [AuditedGenericRepository](../../../lib/data/src/main/java/com/ravcube/jcube/data/repository/AuditedGenericRepository.java)
udostępnia historię Envers przez Spring Data `RevisionRepository`. Fabryka Data
dołącza implementację Spring Data Envers dla repozytoriów tego typu.
[AuditedGenericService](../../../lib/data/src/main/java/com/ravcube/jcube/data/service/AuditedGenericService.java)
udostępnia historię przez warstwę serwisu wraz z operacjami `GenericService`.
Przywracanie kopiuje podstawowe pola biznesowe z rewizji na istniejącą encję.
`restoreLast` wybiera rewizję poprzedzającą ostatnią zmianę.

## Wybór modułu

`common` służy do współdzielenia neutralnych kontraktów, a `api` udostępnia
kontrakty i punkty rozszerzeń. Deklaracja API pobiera potrzebne `core`
przechodnio. Gdy aplikacja importuje typy innej biblioteki, dodaj jej API.
Szczegóły konfiguracji znajdziesz w przewodniku danej rodziny.

## Źródła

- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Indeks dokumentacji](../../../docs/index.md)
- [Katalog modułów](module-catalog.md)
- [Granice modułów](module-boundaries.md)
