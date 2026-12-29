# Security

Uwierzytelnianie JWT, kontekst użytkownika oraz integracje idempotencji i odporności.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("io.github.josipmusa:idempotency-spring-boot-starter:0.2.0")
    implementation("io.github.josipmusa:idempotency-inmemory:0.2.0")
}
```

### Konfiguracja Spring

Zaimportuj konfigurację w klasie aplikacji lub osobnej klasie `@Configuration`.

```java
import com.ravcube.jcube.security.SecurityConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SecurityConfiguration.class)
class ApplicationSecurity {}
```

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
