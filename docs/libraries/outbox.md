# Outbox

Outbox jest częścią artefaktu Event. Zapisuje zdarzenia w PostgreSQL w ramach transakcji biznesowej. Kafka Connect z Debezium odczytuje zatwierdzone wpisy i publikuje je do Kafka.

## Jak zacząć

### Zależności

Dodaj [Event](event.md) i [Data](data.md) oraz sterownik PostgreSQL. Kafka Connect i Debezium uruchom jako osobne usługi. Do kompilacji encji i repozytoriów użyj zależności z przewodnika Data.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:data")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("org.postgresql:postgresql")

}
```

Outbox nie wymaga procesorów adnotacji w aplikacji. Jeśli aplikacja generuje
własne klasy Q dla encji QueryDSL, skonfiguruj procesory według
[Data](data/generation.md). Dla aplikacji odbierającej Kafka włącz profil
opisany w [Kafka](event/kafka.md).

### Konfiguracja Spring

Ustawienie `ravcube.event.outbox.connect.url` uruchamia autokonfigurację Outbox, gdy dostępne są Data i Logger. Pozostałe wymagane ustawienia podaj w YAML.

### application.yml

```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/orders}
    username: ${DATABASE_USER}
    password: ${DATABASE_PASSWORD}
ravcube:
  event:
    outbox:
      schema: public
      event-table: orders_outbox
      attempt-table: orders_outbox_attempt
      trusted-event-packages: com.example.orders.events
      connect:
        url: ${KAFKA_CONNECT_URL:http://localhost:8083}
        name: orders-outbox
        database-host: postgres
        database-port: 5432
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
```

## Przewodniki

- [Konfiguracja Debezium, tabel i odzyskiwanie](outbox/configuration.md)
- [Definiowanie i publikowanie zdarzeń](event/communication.md)
