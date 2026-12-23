# Cache

Przechowuje wartości lokalnie lub we współdzielonym Redisie.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.cache:api")
    implementation("com.ravcube.jcube.lib.cache:core")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube.lib.cache</groupId>
  <artifactId>api</artifactId>
</dependency>
<dependency>
  <groupId>com.ravcube.jcube.lib.cache</groupId>
  <artifactId>core</artifactId>
</dependency>
~~~

</details>

### Redis w aplikacji

Konfiguracja Cache wymaga Spring Context. Aplikacja Spring Boot otrzymuje go
z własnego startera Boot. Przy ręcznej konfiguracji dodaj
`org.springframework:spring-context`.

Lokalny cache wymaga modułów `api` i `core` i działa bez zależności Redis.
Aby użyć profilu `redis`, dodaj do aplikacji starter Boot i skonfiguruj połączenie:

~~~kotlin
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
}
~~~

Możesz też dostarczyć własny `RedisConnectionFactory` i zależności Spring Data
Redis. Wersję wybiera BOM aplikacji.

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CacheApiConfiguration.class)
class CacheConfiguration {}
~~~

Bez profilu `redis` każda instancja ma własną pamięć. Profil `redis` wybiera magazyn Redis.

## Zapis i odczyt

~~~java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Optional;

@Service
class ProductCache {
    private final CacheStore cache;

    ProductCache(CacheStore cache) {
        this.cache = cache;
    }

    void save(String id, String name) {
        cache.put("product:" + id, name, Duration.ofMinutes(5));
    }

    Optional<String> find(String id) {
        return cache.get("product:" + id, String.class);
    }
}
~~~

## Więcej

- [Redis i profile](cache/redis.md)
- [Operacje na kluczach](cache/operations.md)

## Testy integracyjne

- [Redis w testach](../test-modules/redis.md)
