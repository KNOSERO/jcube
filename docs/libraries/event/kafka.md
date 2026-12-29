# Kafka


## Publikacja i odbiór przez Kafka

```mermaid
sequenceDiagram
    participant P as Producent
    participant T as Transakcja
    participant K as Kafka
    participant C as Konsument
    P->>T: Rejestracja zdarzenia KAFKA
    T-->>P: Zakończenie w wybranej fazie
    P->>K: Wiadomość z kluczem
    K->>C: Odczyt w grupie konsumentów
    C->>C: EventListener
```
## Konfiguracja odbiorcy

Dodaj zależności z [Event](../event.md). Włącz profil `kafka`.

```yaml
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
      auto-offset-reset: latest
```

Każda usługa, która ma otrzymać wszystkie zdarzenia, używa własnej grupy. Instancje tej samej usługi mogą współdzielić grupę. Ustaw zaufane pakiety zgodnie z klasami zdarzeń i ogranicz dostęp do brokera.

## Publikacja i odbiór

Adnotacja `@Event(type = EventType.KAFKA, topic = "orders.created")` kieruje zdarzenie do KafkaTemplate. Faza COMMIT dodaje do nazwy tematu `.commit`, a ROLLBACK dodaje `.rollback`. Klucz pochodzi z `DomainEvent.getKey()`. Upewnij się, że temat istnieje i konto aplikacji ma uprawnienia do zapisu lub odczytu.

Odbiorca rejestruje `EventListener<E>` dla klasy zdarzenia. Event tworzy kontener dla tematów typów używanych przez listenery. Serializacja JSON korzysta z konfiguracji profilu Kafka. Uzgodnij format, nazwę klasy i nagłówki typu między producentem a odbiorcą.

Bezpośrednia publikacja odbywa się po zakończeniu transakcji. Błąd wysyłki jest logowany, a aplikacja może utracić wiadomość. Dla trwałej publikacji skonfiguruj [Outbox](../outbox.md). Przy ponownym dostarczeniu zabezpiecz operacje biznesowe przed duplikatami.
