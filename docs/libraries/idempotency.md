# Idempotencja HTTP


## Obsługa ponowionego żądania

```mermaid
flowchart TD
    A[Żądanie z Idempotency-Key] --> B{Stan klucza}
    B -->|Brak| C[Przejęcie klucza i wykonanie]
    C --> D[Zapis odpowiedzi z TTL]
    B -->|Zakończone| E{Zgodna treść?}
    E -->|Tak| F[Zwrócenie zapisanej odpowiedzi]
    E -->|Nie| G[Odrzucenie konfliktu]
    B -->|W toku| H[Oczekiwanie lub timeout]
```
Idempotencja jest częścią artefaktu Security. Chroni operacje HTTP przed ponownym wykonaniem z tym samym kluczem.

## Jak zacząć

Dodaj zależności i konfigurację JWT z [Security](security.md). Starter idempotencji rejestruje obsługę adnotacji przez autokonfigurację Boot. Domyślny magazyn działa w pamięci procesu.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("io.github.josipmusa:idempotency-spring-web:0.2.0")
}
```

Moduł `idempotency-spring-web` udostępnia adnotację używaną w kodzie aplikacji.
Dla wspólnego magazynu dodaj [Cache](cache.md), starter Redis i włącz profil `redis`. Cache rejestruje się automatycznie.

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
