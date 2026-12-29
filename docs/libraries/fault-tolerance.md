# Odporność i OpenFeign


## Stany circuit breaker

```mermaid
stateDiagram-v2
    [*] --> Closed
    Closed --> Open: Przekroczony próg błędów
    Open --> HalfOpen: Upłynął czas oczekiwania
    HalfOpen --> Closed: Udane próby
    HalfOpen --> Open: Nieudane próby
```
Profil Security konfiguruje circuit breaker Resilience4j dla klientów OpenFeign.

## Jak zacząć

Dodaj Security i startery Cloud. Zaimportuj zgodny BOM Spring Cloud według [zgodności wersji](../getting-started/versions.md).

```kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-resilience4j")
}
```

W aplikacji włącz `@EnableFeignClients`. Profil wczytuje ustawienia z biblioteki.

```yaml
spring:
  profiles:
    active: fault-tolerance
ravcube:
  fault-tolerance:
    circuitbreaker:
      sliding-window-type: COUNT_BASED
      sliding-window-size: 10
      minimum-number-of-calls: 5
      failure-rate-threshold: 50
      wait-duration-in-open-state: 10s
      permitted-number-of-calls-in-half-open-state: 3
      automatic-transition-from-open-to-half-open-enabled: true
```

## Klient i fallback

```java
@FeignClient(name = "payments", url = "${payments.url}", fallback = PaymentsFallback.class)
interface PaymentsClient {
    @GetMapping("/payments/{id}")
    Payment get(@PathVariable("id") String id);
}

@Component
class PaymentsFallback implements PaymentsClient {
    public Payment get(String id) {
        throw new IllegalStateException("Payments unavailable");
    }
}
```

Dodaj `payments.url` do konfiguracji aplikacji. Jeśli używasz nazwy usługi w Eureka, pomiń URL i dodaj starter LoadBalancer. Fallback musi być beanem Spring. Dobierz odpowiedź awaryjną do znaczenia operacji.

## Strojenie

Próg błędów jest procentem w oknie wywołań. Po otwarciu obwodu wywołania są wstrzymywane przez skonfigurowany czas. W stanie półotwartym dopuszczana jest ograniczona liczba prób. Dostosuj minimalną liczbę wywołań i rozmiar okna do ruchu usługi.
