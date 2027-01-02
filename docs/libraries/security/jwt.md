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
Dodaj zależność z [Security](../security.md). Konfiguracja działa po ustawieniu
wystawcy JWT, dostarczeniu `JwtDecoder` lub włączeniu lokalnego logowania albo
introspekcji tokenów opaque.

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

W trybie lokalnym role pochodzą z `authorities`. Dla tokenów opaque kontekst
otrzymuje atrybuty i uprawnienia zwrócone przez introspekcję. Dla zewnętrznych
JWT można dostarczyć bean `JwtAuthenticationConverter`, aby mapować claims
specyficzne dla wystawcy. JCube nie zakłada struktury ról danego dostawcy.

## Własne reguły

Jeśli aplikacja definiuje własny `SecurityFilterChain`, domyślna konfiguracja
wycofuje się. Skonfiguruj uwierzytelnienie i reguły dostępu, w tym dostęp do
lokalnego `POST /auth/login`, jeśli jest włączony. Aby zachować kontekst JCube,
dodaj `new ContextFilter()` po `BearerTokenAuthenticationFilter` przez
`addFilterAfter`. Określ uprawnienia dla endpointów aplikacji, w tym subskrypcji
SSE. Domyślny łańcuch jest bezstanowy i przeznaczony dla tokenów Bearer.

Możesz również użyć zwykłego Spring Security z `httpBasic` lub `formLogin`.
W takim łańcuchu dodaj `ContextFilter` po odpowiednim filtrze uwierzytelniania,
np. `BasicAuthenticationFilter`. Dla uwierzytelnienia bez tokenu kontekst
zawiera authorities i nazwę użytkownika w `sub`. Zasady sesji i CSRF ustaw
zgodnie ze sposobem użycia aplikacji.
