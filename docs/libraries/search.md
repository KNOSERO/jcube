# Search

Udostępnia repozytoria Elasticsearch oraz predykaty wyszukiwania.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:search")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>search</artifactId>
</dependency>
~~~

</details>

Dodaj starter Spring Data Elasticsearch i Kotlin stdlib. Wersje ustala BOM aplikacji i wersja Kotlina.

~~~kotlin
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-elasticsearch")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}
~~~

## Konfiguracja

~~~java
import com.ravcube.jcube.search.config.SearchConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SearchConfiguration.class)
class ApplicationSearchConfiguration {}
~~~

Włącz profil `elasticsearch` i wskaż pakiet repozytoriów.

~~~yaml
spring:
  profiles:
    active: elasticsearch
ravcube:
  search:
    base-packages: com.example.orders.search
    uris: http://localhost:9200
~~~

## Repozytorium

~~~java
import com.ravcube.jcube.search.repository.SearchRepository;

interface OrderSearchRepository extends SearchRepository<OrderDocument, String> {}
~~~

`OrderDocument` to dokument aplikacji oznaczony adnotacjami Spring Data Elasticsearch.

## Więcej

- [Predykaty wyszukiwania](search/queries.md)

## Testy integracyjne

- [Elasticsearch w testach](../test-modules/elasticsearch.md)
