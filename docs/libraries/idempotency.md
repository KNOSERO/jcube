# Idempotencja HTTP

Idempotencja jest częścią artefaktu Security. Chroni operacje HTTP przed ponownym wykonaniem z tym samym kluczem.

## Jak zacząć

Dodaj zależności i konfigurację JWT z [Security](security.md). Starter idempotencji rejestruje obsługę adnotacji przez autokonfigurację Boot. Domyślny magazyn działa w pamięci procesu.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("io.github.josipmusa:idempotency-spring-boot-starter:0.2.0")
    implementation("io.github.josipmusa:idempotency-inmemory:0.2.0")
}
```

Dla wspólnego magazynu dodaj [Cache](cache.md) i włącz profil `redis`. Cache rejestruje się automatycznie.

```yaml
spring:
  profiles:
    active: redis
ravcube:
  idempotency:
    key-prefix: idempotency
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
```

## Oznaczanie endpointu

```java
import io.github.josipmusa.idempotency.spring.web.Idempotent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Idempotent(ttl = "PT1H")
@PostMapping("/payments")
PaymentResponse create(@RequestBody PaymentRequest request) {
    return paymentService.create(request);
}
```

Klient przekazuje `Idempotency-Key`. Ponowienie z tym samym kluczem i treścią może zwrócić zapisaną odpowiedź. Użyj nowego klucza dla nowej operacji. Po upływie TTL wpis może wygasnąć i operacja może wykonać się ponownie.

## Magazyn i wiele instancji

Bez beana `CacheStore` konfiguracja JCube wybiera magazyn lokalny. Dla wielu instancji skonfiguruj Redis i wspólny prefiks kluczy. Prefiksy rozdzielają aplikacje korzystające z tego samego magazynu. Zabezpiecz dostęp do Redis, ponieważ odpowiedzi mogą zawierać dane użytkownika.
