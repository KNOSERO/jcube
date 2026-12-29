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

Profile `stream,redis` automatycznie rejestrują Stream i Pub/Sub. Dodaj bibliotekę Logger, aby udostępnić `LoggerFactory`.

### application.yml

Zastosuj [wspólną konfigurację Redis, Stream i Pub/Sub](stream/configuration.md). Ustawia ona profile, połączenie, nazwę usługi i limity SSE.

## Przewodniki

- [Zgłaszanie zmian](stream/refresh.md)
- [Subskrypcje SSE](stream/sse.md)
- [Wspólna konfiguracja Redis, Stream i Pub/Sub](stream/configuration.md)
- [Redis Pub/Sub](pubsub.md)
