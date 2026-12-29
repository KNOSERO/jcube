# Logger

Wspólny kontrakt logowania z implementacją Spring Commons Logging.

## Jak zacząć

### Zależności

Dodaj Logger. Wersję ustala [BOM](../index.md).

```kotlin
dependencies {
    implementation("com.ravcube.jcube:logger")
}
```

### Konfiguracja Spring

Spring Boot automatycznie rejestruje `LoggerFactory`. Możesz dostarczyć własny bean `LoggerFactory`, aby zastąpić domyślną implementację.

### application.yml

```yaml
logging:
  level:
    com.example.orders: INFO
```

Starter Spring Boot zwykle dostarcza Spring Context i backend logowania. Poziomy ustawiaj w konfiguracji aplikacji.

## Przewodniki

- [Logowanie w serwisach](logger/usage.md)
