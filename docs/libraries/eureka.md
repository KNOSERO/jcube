# Eureka

Rejestruje usługę w Eureka i pozwala odkrywać inne usługi po nazwie.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:eureka")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>eureka</artifactId>
</dependency>
~~~

</details>

Dodaj klienta Eureka do aplikacji i zarządzaj wersjami przez zgodny z Boot BOM Spring Cloud (`org.springframework.cloud:spring-cloud-dependencies`). Dla OpenFeign dodaj również jego starter.

~~~kotlin
dependencies {
    implementation(platform("org.springframework.cloud:spring-cloud-dependencies" + ":2026.0.0"))
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    // Opcjonalnie, dla klientów Feign
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
}
~~~

## Konfiguracja

Włącz profil `eureka` i ustaw adres serwera.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: eureka
ravcube:
  eureka:
    default-zones: http://localhost:8761/eureka/
~~~

Przy uruchomieniu klient rejestruje usługę i pobiera rejestr. W aplikacji z OpenFeign możesz wskazać nazwę usługi w `@FeignClient(name = "payments")`. Dodaj konfigurację klientów Feign w aplikacji.

## Testy integracyjne

- [Eureka w testach](../test-modules/eureka.md)
