# JWT i kontekst użytkownika


## Weryfikacja żądania

```mermaid
sequenceDiagram
    participant C as Klient
    participant S as Spring Security
    participant X as Kontekst JCube
    participant A as Endpoint
    C->>S: Authorization Bearer JWT
    S->>S: Weryfikacja tokenu
    alt Token poprawny i dostęp dozwolony
        S->>X: Role i claims
        S->>A: Żądanie
        A-->>C: Odpowiedź
        S->>X: Wyczyszczenie kontekstu
    else Brak dostępu
        S-->>C: 401 lub 403
    end
```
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
