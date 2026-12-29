# Redis Pub/Sub


## Dostarczenie wiadomości

```mermaid
flowchart LR
    P[Publisher] --> R[(Redis)]
    R --> A[Aktywny MessageHandler A]
    R --> B[Aktywny MessageHandler B]
    R -.-> C[Odłączony odbiorca]
    C -. Brak odtwarzania .-> D[Po ponownym połączeniu brak historii]
```
Pakiet `com.ravcube.jcube.pubsub` jest częścią Stream. Rozsyła tekstowe wiadomości między aktywnymi subskrybentami Redis.

## Jak zacząć

```kotlin
dependencies {
    implementation("com.ravcube.jcube:stream")
}
```

Spring Boot rejestruje `Publisher` i odbiorców `MessageHandler` automatycznie po włączeniu profilu `redis`. Stream dostarcza starter Redis podczas działania aplikacji.

Konfigurację połączenia i profilu znajdziesz we wspólnym przewodniku [Redis, Stream i Pub/Sub](stream/configuration.md). Przy samym Pub/Sub pomiń ustawienia Stream i włącz profil `redis`.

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
