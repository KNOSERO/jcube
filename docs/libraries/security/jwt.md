# JWT i kontekst użytkownika

Dodaj startery z [Security](../security.md). Spring Boot rejestruje konfigurację Security po ustawieniu wystawcy JWT lub dostarczeniu własnego `JwtDecoder`. Aplikacja potrzebuje dostępnych kluczy podpisu.

## Wystawca

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${OIDC_ISSUER_URI}
```

Domyślny łańcuch wymaga uwierzytelnienia i włącza JWT. Klient wysyła nagłówek `Authorization: Bearer <token>`. Spring weryfikuje token zgodnie z konfiguracją resource server.

## Role i claims

```java
import com.ravcube.jcube.security.SecurityContext;

List<String> roles = SecurityContext.getRoles();
Map<String, Object> claims = SecurityContext.getClaims();
```

Filtr mapuje authorities z uwierzytelnienia JWT na role i kopiuje claims. Spring domyślnie mapuje scope na authorities z prefiksem `SCOPE_`. Kontekst jest czyszczony po obsłudze żądania. Dla pracy asynchronicznej przekaż potrzebne dane jawnie.

## Własne reguły

Jeśli aplikacja definiuje własny `SecurityFilterChain`, domyślna konfiguracja wycofuje się. Wtedy skonfiguruj uwierzytelnienie, reguły dostępu i mapowanie kontekstu we własnej integracji. Określ uprawnienia dla endpointów aplikacji, w tym subskrypcji SSE.
