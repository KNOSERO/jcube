# Redis Pub/Sub

Pakiet `com.ravcube.jcube.pubsub` jest częścią Stream. Rozsyła tekstowe wiadomości między aktywnymi subskrybentami Redis.

## Jak zacząć

```kotlin
dependencies {
    implementation("com.ravcube.jcube:stream")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework:spring-context")
}
```

```java
import com.ravcube.jcube.pubsub.PubSubConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(PubSubConfiguration.class)
class PubSubConfig {}
```

```yaml
spring:
  profiles:
    active: redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
```

## Publikacja i odbiór

Wstrzyknij `Publisher` i wyślij wiadomość.

```java
long notified = publisher.publish("orders.changed", orderId);
```

Zarejestruj odbiorcę jako bean.

```java
import com.ravcube.jcube.pubsub.MessageHandler;
import org.springframework.stereotype.Component;

@Component
class OrdersHandler implements MessageHandler {
    public String channel() { return "orders.changed"; }
    public void onMessage(String message) { /* odśwież dane */ }
}
```

Wynik publikacji pochodzi z Redis i informuje o liczbie odbiorców. Po rozłączeniu odbiorca może stracić wiadomości. Użyj [Outbox](outbox.md), gdy wymagana jest trwała publikacja. Przy użyciu [Stream](stream.md) konfiguracja Pub/Sub jest importowana automatycznie.
