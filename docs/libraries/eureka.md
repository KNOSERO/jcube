# Eureka

Rejestracja aplikacji i odkrywanie usług przez klienta Eureka.

## Jak zacząć

### Zależności

Dodaj Eureka. Wersję JCube ustala [BOM](../index.md), a wersję klienta Eureka zgodny BOM Spring Cloud.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:eureka")
}
```

### Konfiguracja Spring

Starter Eureka uruchamia autokonfigurację klienta. Klasa aplikacji wymaga standardowego uruchomienia Spring Boot.

```java
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
class OrdersApplication {}
```

### application.yml

```yaml
spring:
  profiles:
    active: eureka
ravcube:
  eureka:
    app-name: orders
    default-zones: ${EUREKA_URL:http://localhost:8761/eureka/}
```

Zaimportuj zgodny ze Spring Boot BOM `org.springframework.cloud:spring-cloud-dependencies`. Autokonfigurację klienta zapewnia starter. Dla wywołań przez Feign dodaj `spring-cloud-starter-openfeign` i skonfiguruj klientów aplikacji.

## Przewodniki

- [Rejestracja i ustawienia klienta](eureka/configuration.md)
