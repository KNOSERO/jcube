# Keycloak

Uruchamia usługę Keycloak na potrzeby testów integracyjnych. Możesz go użyć w testach aplikacji korzystającej z OIDC.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:keycloak")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>keycloak</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.keycloak.KeycloakTestProfiles.TEST_KEYCLOAK_PROFILE;

@SpringBootTest
@ActiveProfiles(TEST_KEYCLOAK_PROFILE)
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil testowy uruchamia kontener i ustawia `ravcube.keycloak.issuer-uri`. Wymagany jest Docker lub zgodne środowisko. Aby użyć go z Spring Security, ustaw `spring.security.oauth2.resourceserver.jwt.issuer-uri` na `${ravcube.keycloak.issuer-uri}` w konfiguracji testowej aplikacji.

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.keycloak.image`, na przykład w `application-test-keycloak.yml`.

~~~yaml
ravcube:
  testcontainers:
    keycloak:
      image: quay.io/keycloak/keycloak:26.0.7
~~~
