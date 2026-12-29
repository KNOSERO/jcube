# Security

Uwierzytelnianie JWT, kontekst użytkownika oraz integracje idempotencji i odporności.

## Jak zacząć

### Zależności

Dodaj Security. Wersję ustala [BOM](../index.md). Startery Security, OAuth2 i idempotencji są zależnościami uruchomieniowymi. Starter Web udostępnia typy HTTP w aplikacji.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
    implementation("org.springframework.boot:spring-boot-starter-web")
}
```

### Konfiguracja Spring

W aplikacji servletowej konfiguracja JWT włącza domyślny łańcuch Security. Własny `SecurityFilterChain` zastępuje domyślny. Konfiguracja działa także z własnym beanem `JwtDecoder`.

### application.yml

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${OIDC_ISSUER_URI}
```

Dla współdzielonej idempotencji skonfiguruj również [Cache](cache.md). Dla OpenFeign i CircuitBreaker dodaj startery Spring Cloud opisane w [odporności](fault-tolerance.md).

## Przewodniki

- [JWT i kontekst użytkownika](security/jwt.md)
- [Idempotencja HTTP](idempotency.md)
- [Circuit breaker i OpenFeign](fault-tolerance.md)
