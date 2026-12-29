---
type: concept
title: "Granice i zależności modułów"
updated: "2026-12-13"
source_count: 2
tags: [architecture, modules, dependencies]
---

# Granice i zależności modułów

## Biblioteki i publikacja

Każda biblioteka w `lib/` jest jednym projektem Gradle i publikuje jeden JAR
pod współrzędnymi `com.ravcube.jcube:<nazwa>`. Źródła i testy znajdują się
w standardowych katalogach `src/main` i `src/test`. Organizuj pakiety według
odpowiedzialności. Nie ma obowiązkowego podziału na moduły api, core i common.

Deklaruj wymagane zależności przez `implementation(...)`, a implementacje
potrzebne tylko w czasie działania przez `runtimeOnly(...)`. Integracje
opcjonalne pozostają `compileOnly(...)`. Biblioteki JCube nie używają `api(...)`.
Konsument importuje [BOM](../../../bom/build.gradle.kts) i dodaje bezpośrednio
typy używane w kodzie aplikacji. Opisuj wymagania w przewodnikach publicznych.
Publiczne kontrakty i konfiguracje Spring pozostają
dostępne. Implementacje powinny mieć widoczność pakietową.
Umieszczaj je w tym samym pakiecie Java co klasy, które ich używają.

Przed zmianą publicznego typu sprawdź jego użycia i testy konsumenckie.
Po zmianie zależności uruchom `:lib:verifyLibraryStructure`, testy biblioteki
i sprawdź opublikowane POM oraz metadane Gradle.

## Rozdzielenie dziedziny i infrastruktury

Reguły biznesowe należą do domeny, a HTTP, Kafka, SSE, Redis, JPA, Keycloak i
Eureka do adapterów. Kontroler i adapter tłumaczą wejście, a następnie
delegują. Biblioteki mają małe publiczne API; unikaj dublowania współdzielonych
kontraktów i przenikania frameworków do warstw neutralnych.

## Logowanie

Biblioteki korzystają z kontraktów `Logger` i `LoggerFactory` biblioteki
[Logger](../../../lib/logger). Backend rejestruje `LoggerConfiguration`.
Nie importuj bezpośrednio SLF4J, Logback ani Commons Logging do kodu domenowego,
aplikacyjnego, Stream lub Event. Loguj kontekst techniczny i błędy bez payloadów
biznesowych, tokenów i nagłówków autoryzacyjnych.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/index.md)
- [Event](../../../docs/libraries/event.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)

## Klasy zagnieżdżone

Prywatne klasy pomocnicze używane przez jednego właściciela umieszczaj w nim jako `private static`, jeśli nie wymagają niezależnej rejestracji, refleksji lub stabilnej nazwy typu. Zachowaj osobne pliki dla kontraktów i typów używanych przez frameworki.
