# Search

Repozytoria Elasticsearch i typowane predykaty wyszukiwania.

## Jak zacząć

### Zależności

Dodaj Search. Starter Elasticsearch i Kotlin są dostępne podczas działania aplikacji. Jeśli kod aplikacji używa adnotacji Spring Data Elasticsearch, dodaj starter również do jej ścieżki kompilacji.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:search")
    // Dla adnotacji i typów Spring Data Elasticsearch w kodzie aplikacji
    implementation("org.springframework.boot:spring-boot-starter-data-elasticsearch")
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
