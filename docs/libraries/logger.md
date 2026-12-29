# Logger

Udostępnia neutralny interfejs logowania z domyślną implementacją Spring.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:logger")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>logger</artifactId>
</dependency>
~~~

</details>

Logger wymaga Spring Context. Starter Spring Boot zwykle go dostarcza. Przy ręcznej konfiguracji dodaj `org.springframework:spring-context`. Biblioteka nie eksportuje zależności przechodnich.

## Konfiguracja

~~~java
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(LoggerConfiguration.class)
class LoggingConfiguration {}
~~~

## Użycie

Wstrzyknij `LoggerFactory` i utwórz logger dla klasy.

~~~java
var logger = loggerFactory.getLogger(OrderService.class);
logger.info("Zapisano zamówienie {}", orderId);
~~~

Poziomy logowania ustaw w konfiguracji Spring Boot. Nie przekazuj tokenów ani danych wrażliwych do logów.

## Przykład serwisu

~~~java
import com.ravcube.jcube.logger.Logger;
import com.ravcube.jcube.logger.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
class OrderService {
    private final Logger logger;

    OrderService(LoggerFactory factory) {
        this.logger = factory.getLogger(OrderService.class);
    }

    void confirm(String id) {
        logger.info("Potwierdzono zamówienie {}", id);
    }
}
~~~
