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
        A->>X: Odczyt bean żądania
        S->>A: Żądanie
        A-->>C: Odpowiedź
        X-->>X: Koniec zakresu żądania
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

Wstrzyknij `SecurityContext` przez konstruktor. Bean ma zakres żądania Spring
i udostępnia niezmienny odczyt danych uwierzytelnienia.

```java
import com.ravcube.jcube.security.SecurityContext;
import org.springframework.stereotype.Service;

@Service
class AccountService {
    private final SecurityContext securityContext;

    AccountService(SecurityContext securityContext) {
        this.securityContext = securityContext;
    }

    String currentUser() {
        return (String) securityContext.getClaims().get("sub");
    }
}
```

`getRoles()` zwraca authorities, a `getClaims()` atrybuty tokenu. Spring domyślnie
mapuje scope na authorities z prefiksem `SCOPE_`. Dla uwierzytelnienia bez tokenu
`sub` zawiera nazwę użytkownika. Przy braku uwierzytelnienia obie kolekcje są puste.

Spring tworzy obiekt przy pierwszym użyciu w żądaniu i usuwa go po zakończeniu
żądania. Dane są odczytywane z uwierzytelnienia Spring Security w chwili utworzenia
beana. Przy pracy asynchronicznej przekaż potrzebne dane jawnie.

W trybie lokalnym role pochodzą z `authorities`. Dla tokenów opaque kontekst
otrzymuje atrybuty i uprawnienia zwrócone przez introspekcję. Dla zewnętrznych
JWT można dostarczyć bean `JwtAuthenticationConverter`, aby mapować claims
specyficzne dla wystawcy. JCube nie zakłada struktury ról danego dostawcy.

## Własne reguły

Bean działa również z własnym `SecurityFilterChain`, w tym z `httpBasic` lub
`formLogin`. Skonfiguruj uwierzytelnienie i reguły dostępu aplikacji. Domyślny
łańcuch JWT jest bezstanowy i przeznaczony dla tokenów Bearer.

Wywołuj kontekst po uwierzytelnieniu. Jeśli używasz go w filtrze, który działa
przed uwierzytelnieniem, bean zapamięta stan anonimowy do końca żądania.
