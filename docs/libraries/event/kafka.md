# Kafka i trwała publikacja

Zaimportuj `EventConfiguration` i aktywuj profil `kafka` w odbiorcy.
Skonfiguruj adres brokera, grupę konsumenta i zaufane pakiety zdarzeń.

~~~yaml
spring:
  profiles:
    active: kafka
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
ravcube:
  kafka:
    consumer:
      group-id: orders
      trusted-packages: com.example.orders.events
~~~

`EventType.KAFKA` wysyła wiadomość po commit lub rollback. Awaria procesu przed
wysłaniem może spowodować utratę wiadomości. Dla trwałej publikacji ustaw
`EventType.OUTBOX` i skonfiguruj [Outbox](../outbox.md).

Temat zawiera sufiks `.commit` lub `.rollback`. Ustaw osobną grupę konsumentów
dla każdej usługi, która ma otrzymać wszystkie wiadomości. W Boot 4 automatyczna
konfiguracja Kafka wymaga `org.springframework.boot:spring-boot-kafka`.
