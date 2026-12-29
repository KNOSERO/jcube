# Logger

Wspólny kontrakt logowania z implementacją Spring Commons Logging.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:logger")
    implementation("org.springframework:spring-context")
}
```

### Konfiguracja Spring

Zaimportuj konfigurację w klasie aplikacji lub osobnej klasie `@Configuration`.

```java
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(LoggerConfiguration.class)
class LoggingConfiguration {}
```

### application.yml

```yaml
logging:
  level:
    com.example.orders: INFO
```

Starter Spring Boot zwykle dostarcza Spring Context i backend logowania. Poziomy ustawiaj w konfiguracji aplikacji.

## Przewodniki

- [Logowanie w serwisach](logger/usage.md)
