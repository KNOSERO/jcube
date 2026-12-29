# Event

Publikacja zdarzeń w transakcji, lokalne listenery, Kafka i trwała publikacja przez Outbox.

## Jak zacząć

### Zależności

Dodaj Event. Logger, Spring Kafka i Jackson są zależnościami uruchomieniowymi Event. Wersję JCube ustala [BOM](../index.md).

```kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    // Gdy aplikacja używa @Transactional
    implementation("org.springframework:spring-tx")
}
```

### Konfiguracja Spring

Spring Boot automatycznie rejestruje `EventPublisher` po dodaniu Event. Wstrzyknij go do serwisu aplikacji.

### application.yml

```yaml
spring:
  application:
    name: orders
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
ravcube:
  kafka:
    consumer:
      group-id: orders
      trusted-packages: com.example.orders.events
```

W odbiorcy Kafka aktywuj profil `kafka`. Dla Outbox dodaj Data i konfigurację z [przewodnika Outbox](outbox.md). Publikacja wymaga aktywnej transakcji.

Przy użyciu publikacji JCube zbudowanej z Boot 4 w aplikacji Boot 3 wyklucz
`org.springframework.boot:spring-boot-kafka` z zależności Event. Boot 3 udostępnia
autokonfigurację Kafka w swoim starterze.

## Przewodniki

- [Definiowanie i obsługa zdarzeń](event/communication.md)
- [Commit i rollback](event/transactions.md)
- [Kafka](event/kafka.md)
- [Outbox](outbox.md)
