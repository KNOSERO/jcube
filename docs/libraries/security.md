# Security

Zabezpiecza żądania Spring tokenem JWT i udostępnia dane uwierzytelnionego użytkownika. Artefakt zawiera też [Idempotency](idempotency.md) i [Odporność](fault-tolerance.md).

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>security</artifactId>
</dependency>
~~~

</details>

Dodaj startery Spring Security i Web oraz zależności idempotencji. Biblioteka nie eksportuje ich przechodnio.

~~~kotlin
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("io.github.josipmusa:idempotency-spring-boot-starter:0.2.0")
    implementation("io.github.josipmusa:idempotency-inmemory:0.2.0")
}
~~~

Opcjonalnie dodaj [Cache](cache.md) dla współdzielonego magazynu idempotencji.
Dla [odporności](fault-tolerance.md) dodaj startery Spring Cloud OpenFeign i CircuitBreaker.

## Konfiguracja

~~~java
import com.ravcube.jcube.security.SecurityConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SecurityConfiguration.class)
class SecurityConfiguration {}
~~~

Skonfiguruj adres wystawcy tokenów OIDC w ustawieniach Spring Security.

~~~yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://identity.example.com/realms/orders
~~~

Po zaimportowaniu konfiguracji żądania wymagają tokenu w nagłówku
`Authorization: Bearer <token>`. Logowanie i odświeżanie tokenów obsługuje
klient lub dostawca tożsamości.

Jeśli aplikacja definiuje własny `SecurityFilterChain`, konfiguracja domyślna
wycofuje się. W takim przypadku aplikacja odpowiada również za udostępnienie
danych w `SecurityContext`.

## Dane użytkownika

~~~java
import com.ravcube.jcube.security.SecurityContext;

var roles = SecurityContext.getRoles();
var claims = SecurityContext.getClaims();
~~~

Kontekst jest dostępny podczas obsługi uwierzytelnionego żądania i jest czyszczony
po jego zakończeniu. Role pochodzą z authorities Spring Security, domyślnie
mapowanych ze scope tokenu na uprawnienia `SCOPE_*`.

## Migracja

Zastąp zależności `com.ravcube.jcube:idempotency` i
`com.ravcube.jcube:fault-tolerance` zależnością `com.ravcube.jcube:security` i dodaj wymagane startery zgodnie z powyższą konfiguracją.
Importuj `com.ravcube.jcube.security.SecurityConfiguration` zamiast
`SecurityApiConfiguration`. Idempotencja włącza się przez autokonfigurację
Spring Boot. Ustawienia odporności nadal wymagają profilu `fault-tolerance`.
