# Moduły testowe

Moduły `test:*` są wewnętrznymi narzędziami repozytorium JCube. Uruchamiają
usługi w Testcontainers i przekazują adresy do Spring Boot. Nie są publikowane
w Maven ani uwzględniane w BOM.

## Użycie w repozytorium

Dodaj potrzebny projekt w zakresie testowym.

~~~kotlin
dependencies {
    testImplementation(project(":test:redis"))
}
~~~

Do testów Spring Boot dodaj także `spring-boot-starter-test`. Wersję startera
ustala BOM Spring Boot aplikacji.

## Profile testowe

Aktywuj profil biblioteki i odpowiadający mu profil testowy w `@ActiveProfiles`.
Profil testowy uruchamia kontener i dostarcza adres połączenia. Bez niego
aplikacja może połączyć się z adresem skonfigurowanym lokalnie.

Testy wymagają działającego Dockera lub zgodnego środowiska.

## Wybierz usługę

- [Redis](redis.md)
- [Kafka](kafka.md)
- [PostgreSQL](postgresql.md)
- [Elasticsearch](elasticsearch.md)
- [Keycloak](keycloak.md)
- [Eureka](eureka.md)
- [Oczekiwanie na warunek](awaitility.md)
- [Wspólna infrastruktura](common.md)
