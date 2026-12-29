# Search

Repozytoria Elasticsearch i typowane predykaty wyszukiwania.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:search")
    implementation("org.springframework.boot:spring-boot-starter-data-elasticsearch")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}
```

### Konfiguracja Spring

Profil `elasticsearch` automatycznie włącza konfigurację repozytoriów Search. Ustaw pakiety repozytoriów w YAML.

### application.yml

```yaml
spring:
  profiles:
    active: elasticsearch
ravcube:
  search:
    base-packages: com.example.orders.search
    uris: ${RAVCUBE_SEARCH_URIS:http://localhost:9200}
    username: ${RAVCUBE_SEARCH_USERNAME:}
    password: ${RAVCUBE_SEARCH_PASSWORD:}
    connection-timeout: 1s
    socket-timeout: 30s
```

## Przewodniki

- [Repozytoria i serwis](search/repositories.md)
- [Predykaty](search/queries.md)
