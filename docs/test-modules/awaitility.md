# Oczekiwanie na warunek

Moduł udostępnia `Eventually` do sprawdzania wyników operacji asynchronicznych.

~~~kotlin
dependencies {
    testImplementation(project(":test:awaitility"))
}
~~~

~~~java
import com.ravcube.jcube.test.awaitility.Eventually;
import java.time.Duration;

Eventually.until(
    Duration.ofSeconds(10),
    Duration.ofMillis(100),
    () -> listener.hasReceived("order-1")
);
~~~

Pierwszy czas określa limit oczekiwania, drugi odstęp między sprawdzeniami. `untilAsserted` pozwala ponawiać asercje.
