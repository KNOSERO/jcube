# Security

Uwierzytelnianie Spring Security, kontekst użytkownika oraz integracje idempotencji i odporności.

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

Wybierz lokalne logowanie lub zewnętrzny serwer OAuth2/OIDC. JCube korzysta
z interfejsów Spring Security i nie wymaga biblioteki konkretnego dostawcy.
Domyślny łańcuch w aplikacji servletowej wymaga uwierzytelnienia. Własny
`SecurityFilterChain` zastępuje ten łańcuch i pozwala ustalić reguły dostępu.

### Zewnętrzny dostawca JWT

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${OIDC_ISSUER_URI}
          audiences: ${API_AUDIENCE}
```

Wystawca może być dowolnym dostawcą zgodnym z OIDC. Spring pobiera klucze
z metadanych wystawcy. Można też podać `jwk-set-uri` lub bean `JwtDecoder`.
Skonfiguruj audience odpowiadające temu API i zaufanego wystawcę.

### Lokalne logowanie

```yaml
ravcube:
  security:
    local:
      enabled: true
      secret: ${LOCAL_JWT_SECRET}
      issuer: my-service
      expiration: 15m
```

Podaj losowy sekret o długości co najmniej 32 bajtów UTF-8. Aplikacja dostarcza
bean `UserDetailsService`, który odczytuje użytkowników i zakodowane hasła.
Domyślny `PasswordEncoder` obsługuje formaty z prefiksem, np. `{bcrypt}`.
Własny bean `PasswordEncoder` zastępuje domyślny.

```java
@Bean
UserDetailsService users(AccountRepository accounts) {
    return username -> accounts.findByUsername(username)
            .map(account -> User.withUsername(account.username())
                    .password(account.passwordHash())
                    .authorities(account.authorities())
                    .build())
            .orElseThrow(() -> new UsernameNotFoundException(username));
}
```

`AccountRepository` i model konta należą do aplikacji. Żądanie
`POST /auth/login` przyjmuje JSON z polami `username` i `password`. Odpowiedź
zawiera `accessToken`, `tokenType` i `expiresIn` w sekundach. Token HS256
przenosi nazwę użytkownika w `sub` i uprawnienia w `authorities`.
Rejestrację, reset haseł, ograniczanie prób logowania i rotację sekretu
konfiguruje aplikacja lub infrastruktura. Używaj HTTPS. Każdy posiadacz
sekretu może podpisywać tokeny.

### Zewnętrzny dostawca tokenów opaque

```yaml
ravcube:
  security:
    opaque:
      enabled: true
spring:
  security:
    oauth2:
      resourceserver:
        opaquetoken:
          introspection-uri: ${TOKEN_INTROSPECTION_URI}
          client-id: ${TOKEN_CLIENT_ID}
          client-secret: ${TOKEN_CLIENT_SECRET}
```

Alternatywnie dostarcz bean `OpaqueTokenIntrospector`. Wybierz jeden tryb
walidacji na aplikację. Szczegóły mapowania i własnej konfiguracji opisuje
[przewodnik tokenów](security/jwt.md).

Dla współdzielonej idempotencji skonfiguruj również [Cache](cache.md). Dla OpenFeign i CircuitBreaker dodaj startery Spring Cloud opisane w [odporności](fault-tolerance.md).

## Przewodniki

- [JWT i kontekst użytkownika](security/jwt.md)
- [Idempotencja HTTP](idempotency.md)
- [Circuit breaker i OpenFeign](fault-tolerance.md)
