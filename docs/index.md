# Pierwsze kroki

Dodaj JCube do aplikacji Spring Boot i wybierz biblioteki potrzebne w projekcie.

- [Wybierz bibliotekę według potrzeby](getting-started/project-map.md)
- [Skonfiguruj aplikację i profile](getting-started/configuration.md)
- [Przejdź do testów integracyjnych](test-modules/index.md)

## Wymagania

Przykłady zakładają aplikację Spring Boot z JDK 21. Domyślną wersją projektu jest Boot 4.2.0. JCube wspiera też Boot 3.5.6. Aktualną macierz znajdziesz w [zgodności wersji](getting-started/versions.md).

## 1. Skonfiguruj repozytorium

Z Maven Central można pobierać opublikowane tam pakiety bez tokena. W `settings.gradle.kts` wystarczy dodać:

~~~kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
~~~

Maven ma Central domyślnie skonfigurowane.

Wersje z gałęzi `release/*` można opublikować w Maven Central ręcznie przez workflow Release JCube. Publikacja korzysta z gotowych artefaktów udanego wydania. Dostępność pakietów zależy od pomyślnego zakończenia publikacji. Dla wydań dostępnych wyłącznie w GitHub Packages użyj konfiguracji poniżej.

<details>
<summary>Pobieranie z GitHub Packages</summary>

Ustaw `GITHUB_ACTOR` i `GITHUB_TOKEN`. Token musi mieć dostęp do odczytu pakietów. Przechowuj go w sekretach środowiska lub CI.

W Gradle dodaj do sekcji `repositories`:

~~~kotlin
maven("https://maven.pkg.github.com/knosero/jcube") {
    credentials {
        username = providers.environmentVariable("GITHUB_ACTOR").orNull
        password = providers.environmentVariable("GITHUB_TOKEN").orNull
    }
}
~~~

W Maven dodaj repozytorium w `pom.xml`.

~~~xml
<repositories>
  <repository>
    <id>jcube</id>
    <url>https://maven.pkg.github.com/knosero/jcube</url>
  </repository>
</repositories>
~~~

W `~/.m2/settings.xml` użyj tego samego identyfikatora.

~~~xml
<settings>
  <servers>
    <server>
      <id>jcube</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
~~~

</details>

## 2. Dodaj BOM

BOM JCube ustala wersje bibliotek i modułów testowych. Zastąp przykładową wersję wersją wydania JCube, którego używasz.

~~~kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
}
~~~

Wersje Spring dopasuj do aplikacji zgodnie z [macierzą wersji](getting-started/versions.md). BOM Cloud dodaj, gdy korzystasz z integracji Spring Cloud. Jeśli aplikacja już zarządza tymi wersjami, zachowaj jej konfigurację.

<details>
<summary>Konfiguracja Maven</summary>

W Maven zaimportuj BOM w `dependencyManagement`. Spring Boot powinien być zarządzany przez rodzica Boot lub jego BOM. Dla integracji Cloud dodaj też BOM zgodny z wersją Boot.

~~~xml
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
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-dependencies</artifactId>
      <version>2026.0.0</version>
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
~~~

Jeśli używasz `spring-boot-starter-parent`, możesz pominąć import `spring-boot-dependencies`.

</details>

## 3. Wybierz biblioteki

Dodaj wybrane pakiety do zależności aplikacji. BOM JCube ustala ich wersje.
W Gradle użyj `implementation("grupa:artefakt")`. W Maven wpisz grupę jako
`groupId`, a artefakt jako `artifactId`. Kliknij nazwę biblioteki, aby przejść
do konfiguracji i przykładów użycia.

| Biblioteka | Pakiet Maven / Gradle | Zastosowanie |
| --- | --- | --- |
| [Data](libraries/data.md) | `com.ravcube.jcube.lib.data:api` | Repozytoria JPA, QueryDSL i widoki |
| [Cache](libraries/cache.md) | `com.ravcube.jcube.lib.cache:api` | Pamięć lokalna i Redis |
| [Event](libraries/event.md) | `com.ravcube.jcube.lib.event:api` | Zdarzenia lokalne i Kafka |
| [Outbox](libraries/outbox.md) | `com.ravcube.jcube.lib.outbox:api` | Trwała publikacja zdarzeń |
| [Search](libraries/search.md) | `com.ravcube.jcube.lib.search:api` | Wyszukiwanie w Elasticsearch |
| [Stream](libraries/stream.md) | `com.ravcube.jcube.lib.stream:api` | Subskrypcje SSE |
| [Pub/Sub](libraries/pubsub.md) | `com.ravcube.jcube.lib.pubsub:api` | Komunikacja przez Redis Pub/Sub |
| [Logger](libraries/logger.md) | `com.ravcube.jcube.lib.logger:api` | Logowanie aplikacyjne |
| [Idempotency](libraries/idempotency.md) | `com.ravcube.jcube.lib.idempotency:core` | Ochrona przed powtórzeniem żądania |
| [Security](libraries/security.md) | `com.ravcube.jcube.lib.security:api` | Uwierzytelnianie i Keycloak |
| [Eureka](libraries/eureka.md) | `com.ravcube.jcube.lib.eureka:api` | Rejestracja i odkrywanie usług |
| [Odporność](libraries/fault-tolerance.md) | `com.ravcube.jcube.lib.fault-tolerance:core` | Circuit breaker dla OpenFeign |

Pakiety `api` pobierają implementacje przechodnio. Gdy biblioteka udostępnia
pakiet `core`, dodaj go bezpośrednio zgodnie z jej przewodnikiem.

## Co dalej?

Konfiguracje i profile znajdziesz w [przewodniku konfiguracji](getting-started/configuration.md).

Skonfiguruj wybraną bibliotekę lub przejdź do [testów integracyjnych](test-modules/index.md).
