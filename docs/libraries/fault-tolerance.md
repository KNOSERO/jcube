# Odporność

Konfiguruje circuit breaker dla wywołań OpenFeign. Klienta OpenFeign dodaj osobno przez starter Spring Cloud OpenFeign.

Pakiet biblioteki [Security](security.md).

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>security</artifactId>
</dependency>
~~~

</details>

Dodaj `org.springframework.cloud:spring-cloud-starter-openfeign` oraz
`org.springframework.cloud:spring-cloud-starter-circuitbreaker-resilience4j`.
Wersje wybierz z BOM Spring Cloud zgodnego z wersją Spring Boot.

## Konfiguracja

Włącz profil `fault-tolerance`. Jeżeli korzystasz z Eureka, aktywuj oba profile.

~~~yaml
spring:
  profiles:
    active: eureka,fault-tolerance
ravcube:
  fault-tolerance:
    circuitbreaker:
      failure-rate-threshold: 50
      wait-duration-in-open-state: 10s
~~~

Po przekroczeniu progu błędów mechanizm czasowo otwiera obwód. Dla klienta Feign możesz zdefiniować fallback zgodnie z konfiguracją Spring Cloud.
