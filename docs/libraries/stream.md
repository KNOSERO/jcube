# Stream

Subskrypcje SSE i sygnały odświeżenia przekazywane między instancjami przez Redis Pub/Sub.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:stream")
    implementation("com.ravcube.jcube:logger")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework:spring-tx")
    implementation("com.fasterxml.jackson.core:jackson-databind")
}
```

### Konfiguracja Spring

Zaimportuj konfigurację w klasie aplikacji lub osobnej klasie `@Configuration`.

```java
import com.ravcube.jcube.stream.StreamConfiguration;
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({StreamConfiguration.class, LoggerConfiguration.class})
class StreamsConfiguration {}
```

### application.yml

```yaml
spring:
  application:
    name: orders
  profiles:
    active: stream,redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
  stream:
    path: /streams
    timeout: 30m
    max-ids-per-subscription: 100
    max-subscriptions: 1000
```

## Przewodniki

- [Zgłaszanie zmian](stream/refresh.md)
- [Subskrypcje SSE](stream/sse.md)
- [Profile i limity](stream/configuration.md)
- [Redis Pub/Sub](pubsub.md)
