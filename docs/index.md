# Jak zacząć

## Jak uruchamiają się biblioteki

```mermaid
flowchart TD
    A[Aplikacja Spring Boot] --> B[Zależności na classpath]
    B --> C[AutoConfiguration.imports]
    C --> D[Główna autokonfiguracja modułu]
    D --> E{Profile i pozostałe warunki}
    E -->|Spełnione| F[Importowane konfiguracje i beany]
    E -->|Niespełnione| G[Pomijana konfiguracja lub jej część]
```

Warunki mogą znajdować się na głównej autokonfiguracji, importowanej konfiguracji lub pojedynczym beanie. Profile włącza aplikacja Spring Boot.

JCube dostarcza biblioteki dla aplikacji Spring Boot. Wybierz moduł w menu i zastosuj jego konfigurację.

## Wymagania

Przykłady używają JDK 21 i Gradle Kotlin DSL. Wersje Spring Boot i Spring Cloud dobierz według [zgodności wersji](getting-started/versions.md).

## Repozytorium i BOM

W `settings.gradle.kts` skonfiguruj Maven Central.

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
```

W `build.gradle.kts` zaimportuj BOM Spring Boot i JCube. Dla Eureka i OpenFeign dodaj zgodny BOM Spring Cloud.

```kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation(platform("org.springframework.cloud:spring-cloud-dependencies:2026.0.0"))
}
```

Wersja JCube jest przykładowa. Użyj wersji opublikowanego wydania. Jeśli aplikacja już zarządza wersjami Spring, zachowaj jej konfigurację.

JCube dostarcza wymagane zależności podczas działania aplikacji. Jeśli kod
aplikacji bezpośrednio używa typów Spring, QueryDSL lub Blaze, dodaj je również
do zależności kompilacyjnych. Przewodniki wskazują integracje opcjonalne,
sterowniki i procesory adnotacji.

<details>
<summary>Maven</summary>

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>4.2.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <dependency>
      <groupId>com.ravcube.jcube</groupId>
      <artifactId>bom</artifactId>
      <version>1.2.3</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Dla Spring Cloud dodaj analogiczny import `org.springframework.cloud:spring-cloud-dependencies`. Zależności z przewodników wpisz w `dependencies`, zachowując wskazane klasyfikatory i zakresy.

</details>

<details>
<summary>GitHub Packages</summary>

Dla wydań w GitHub Packages dodaj repozytorium i dane dostępowe z sekretów środowiska.

```kotlin
maven("https://maven.pkg.github.com/knosero/jcube") {
    credentials {
        username = providers.environmentVariable("GITHUB_ACTOR").orNull
        password = providers.environmentVariable("GITHUB_TOKEN").orNull
    }
}
```

W Maven ustaw ten URL w `repositories` i zgodny identyfikator serwera w `settings.xml`.

</details>

## Wybór modułu

| Moduł | Zastosowanie |
| --- | --- |
| [Data](libraries/data.md) | JPA, QueryDSL, Blaze i Envers |
| [Cache](libraries/cache.md) | Pamięć lokalna i Redis |
| [Event](libraries/event.md) | Zdarzenia, Kafka i Outbox |
| [Search](libraries/search.md) | Elasticsearch |
| [Stream](libraries/stream.md) | SSE i Redis Pub/Sub |
| [Logger](libraries/logger.md) | Logowanie aplikacyjne |
| [Security](libraries/security.md) | JWT, idempotencja i odporność |
| [Eureka](libraries/eureka.md) | Rejestracja i odkrywanie usług |

JCube publikuje własne klasy. Aplikacja deklaruje potrzebne biblioteki Spring, sterowniki i pozostałe integracje. Spring Boot rejestruje konfiguracje automatycznie. Przewodniki pokazują zależności, warunki aktywacji i YAML.
