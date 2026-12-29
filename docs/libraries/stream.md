# Stream

Subskrypcje SSE i sygnały odświeżenia przekazywane między instancjami przez Redis Pub/Sub.

## Jak zacząć

### Zależności

Dodaj Stream. Wersję ustala [BOM](../index.md). Logger i starter Redis są dostępne podczas działania aplikacji. Starter Web udostępnia typy HTTP w kodzie aplikacji.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:stream")
    implementation("org.springframework.boot:spring-boot-starter-web")
}
```

### Konfiguracja Spring

Profile `stream,redis` automatycznie rejestrują Stream i Pub/Sub.

### application.yml

Zastosuj [wspólną konfigurację Redis, Stream i Pub/Sub](stream/configuration.md). Ustawia ona profile, połączenie, nazwę usługi i limity SSE.

## Przewodniki

- [Zgłaszanie zmian](stream/refresh.md)
- [Subskrypcje SSE](stream/sse.md)
- [Wspólna konfiguracja Redis, Stream i Pub/Sub](stream/configuration.md)
- [Redis Pub/Sub](pubsub.md)
