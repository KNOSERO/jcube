# Cache

Magazyn klucz–wartość w pamięci aplikacji albo w Redisie.

## Jak zacząć

### Zależności

Dodaj Cache. Wersję ustala [BOM](../index.md). Dla profilu Redis dodaj też starter Redis do aplikacji.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:cache")
    // Tylko dla profilu redis
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
}
```

### Konfiguracja Spring

Spring Boot automatycznie rejestruje `CacheStore`. Profil `redis` wybiera Redis, a bez niego działa magazyn lokalny.

### application.yml

```yaml
spring:
  profiles:
    active: redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    database: 0
    username: ${REDIS_USERNAME:}
    password: ${REDIS_PASSWORD:}
    timeout: 2s
```

Dla pamięci lokalnej pomiń starter Redis i profil `redis`. Każda instancja ma wtedy osobny magazyn.

## Przewodniki

- [Operacje na kluczach](cache/operations.md)
- [Redis i profile](cache/redis.md)
