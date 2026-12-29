# Debezium, tabele i odzyskiwanie


## Przepływ trwałego zdarzenia

```mermaid
sequenceDiagram
    participant A as Aplikacja
    participant P as PostgreSQL
    participant D as Debezium w Kafka Connect
    participant K as Kafka
    A->>P: Dane biznesowe i Outbox w transakcji COMMIT
    P-->>A: Commit
    P-->>D: Zmiana tabeli przez WAL
    D->>K: Zdarzenie po transformacji
    Note over A,P: Dla fazy ROLLBACK próba jest zapisywana niezależnie
    Note over A,P: Po rollback lub odzyskaniu powstaje wpis Outbox
```
## PostgreSQL i Kafka Connect

Przygotuj PostgreSQL z `wal_level=logical`. Konto replikacji musi mieć uprawnienia do replikacji i odczytu tabeli zdarzeń. Zapewnij możliwość utworzenia publikacji i slotu replikacji zgodnie z zasadami administracji bazy. Kafka Connect musi mieć zainstalowany konektor PostgreSQL Debezium i transformację Outbox Event Router.

Aplikacja rejestruje konfigurację konektora przez REST Kafka Connect po uruchomieniu. Adres Connect musi być dostępny z aplikacji, a `database-host` z procesu Connect. Użyj unikalnej nazwy konektora dla każdego wdrożenia i oddzielnych zasobów replikacji.

## Ustawienia

```yaml
ravcube:
  event:
    outbox:
      schema: public
      event-table: orders_outbox
      attempt-table: orders_outbox_attempt
      trusted-event-packages: com.example.orders.events
      recovery-stale-after-seconds: 120
      recovery-interval-ms: 30000
      connect:
        url: ${KAFKA_CONNECT_URL:http://localhost:8083}
        name: orders-outbox
        database-host: postgres
        database-port: 5432
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
        username: ${CONNECT_USER:}
        password: ${CONNECT_PASSWORD:}
```

Nazwy schematu i tabel muszą zaczynać się małą literą lub podkreśleniem i zawierać tylko małe litery, cyfry i podkreślenia. Nazwa konektora zaczyna się literą i może zawierać małe litery, cyfry i łączniki. Ustaw oba pola uwierzytelnienia Connect albo pozostaw oba puste. Hasła przechowuj w sekretach.

## Schemat danych

Migracje aplikacji powinny utworzyć tabelę zdarzeń i tabelę prób zgodnie z mapowaniem encji Outbox. Tabela zdarzeń zawiera identyfikator, typ agregatu, klucz, typ zdarzenia, treść JSONB, źródło i czas utworzenia. Tabela prób przechowuje stan, czas oraz dane potrzebne do publikacji po rollbacku. Zapewnij indeks stanu i czasu dla odzyskiwania. Sprawdź mapowania w `OutboxEventEntity` i `OutboxAttemptEntity` przy przygotowaniu migracji.

Konektor obserwuje tabelę zdarzeń, używa klucza agregatu i kieruje wiadomość do tematu na podstawie typu agregatu. Nagłówki zawierają źródło i typ. Monitoruj opóźnienie replikacji, status konektora, miejsce na WAL i wzrost tabel.

## Commit, rollback i awarie

Dla COMMIT zapis zdarzenia należy do transakcji biznesowej. Dla ROLLBACK biblioteka zapisuje próbę w niezależnej transakcji i po wycofaniu zapisuje zdarzenie. Zaplanowane odzyskiwanie sprawdza stare oczekujące próby. Próg czasu i odstęp sprawdzania ustawiają właściwości `recovery-stale-after-seconds` i `recovery-interval-ms`.

Rejestracja konektora ponawia próby po błędach połączenia. Monitoruj logi i stan konektora w API Connect. Zaplanuj retencję tabel i obsługę duplikatów po ponownym dostarczeniu.
