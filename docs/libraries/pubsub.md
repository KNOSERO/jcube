# Pub/Sub

Pakiet `com.ravcube.jcube.pubsub` jest częścią modułu [Stream](stream.md). Udostępnia komunikację między instancjami przez Redis.

Rozsyła tekstowe sygnały pomiędzy aktywnymi subskrybentami Redis.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:stream")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>stream</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.pubsub.PubSubConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(PubSubConfiguration.class)
class ApplicationPubSubConfiguration {}
~~~

Włącz profil `redis`. Ustaw połączenie według [Cache](cache/redis.md).
Dodaj do aplikacji `org.springframework.boot:spring-boot-starter-data-redis`.
Moduł Stream nie pobiera startera Redis w czasie uruchomienia.
Przy ręcznej konfiguracji dostarcz również Spring Context i Spring Data Redis.

## Publikacja i odbiór

Wstrzyknij `Publisher` i wyślij wiadomość.

~~~java
long notified = publisher.publish("orders.changed", orderId);
~~~

Zarejestruj odbiorcę jako bean.

~~~java
import com.ravcube.jcube.pubsub.MessageHandler;
import org.springframework.stereotype.Component;

@Component
class OrdersHandler implements MessageHandler {
    public String channel() { return "orders.changed"; }
    public void onMessage(String message) { /* odśwież dane */ }
}
~~~

Redis Pub/Sub dostarcza wiadomości aktywnym odbiorcom. Po rozłączeniu odbiorca może stracić sygnał.

## Testy integracyjne

- [Redis w testach](../test-modules/redis.md)
