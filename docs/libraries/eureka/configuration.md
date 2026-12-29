# Rejestracja i odkrywanie usług


## Odkrywanie instancji

```mermaid
sequenceDiagram
    participant A as Usługa A
    participant E as Eureka
    participant B as Usługa B
    B->>E: Rejestracja i odnowienie dzierżawy
    A->>E: Pobranie rejestru
    E-->>A: Lista instancji
    A->>B: Wywołanie przez Feign i LoadBalancer
```
Dodaj klienta Eureka i zgodny BOM Spring Cloud według [Eureka](../eureka.md). Profil `eureka` mapuje ustawienia JCube na właściwości klienta Spring Cloud.

## Adres i nazwa

```yaml
spring:
  profiles:
    active: eureka
ravcube:
  eureka:
    app-name: orders
    default-zones: ${EUREKA_URL:http://localhost:8761/eureka/}
    client:
      fetch-registry: true
      register-with-eureka: true
      registry-fetch-interval-seconds: 5
      instance-info-replication-interval-seconds: 10
      initial-instance-info-replication-interval-seconds: 10
      eureka-service-url-poll-interval-seconds: 30
      eureka-server-connect-timeout-seconds: 2
      eureka-server-read-timeout-seconds: 3
    instance:
      lease-renewal-interval-in-seconds: 10
      lease-expiration-duration-in-seconds: 30
```

Wartości powyżej odpowiadają domyślnym ustawieniom profilu poza nazwą aplikacji. Odświeżanie rejestru wpływa na opóźnienie wykrycia zmian. Czas wygaśnięcia dzierżawy powinien uwzględniać okres jej odnawiania.

## Wywołania przez Feign

Dodaj `org.springframework.cloud:spring-cloud-starter-openfeign` i `org.springframework.cloud:spring-cloud-starter-loadbalancer`. Włącz skanowanie klientów przez `@EnableFeignClients`.

```java
@FeignClient(name = "payments")
interface PaymentsClient {
    @GetMapping("/payments/{id}")
    Payment get(@PathVariable("id") String id);
}
```

Importuj adnotacje z `org.springframework.cloud.openfeign` i `org.springframework.web.bind.annotation`. Nazwa klienta odpowiada nazwie zarejestrowanej usługi. Przy odporności zobacz [Circuit breaker](../fault-tolerance.md).
