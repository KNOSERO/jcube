# Logowanie w serwisach


## Przekazanie wpisu do backendu

```mermaid
flowchart LR
    A[Serwis] --> L[Logger]
    L --> F{Poziom włączony?}
    F -->|Tak| B[Backend logowania]
    F -->|Nie| D[Pominięcie wpisu]
```
Dodaj [Logger](../logger.md) do aplikacji Spring Boot. Wstrzyknij `LoggerFactory` i utwórz logger dla klasy.

```java
import com.ravcube.jcube.logger.Logger;
import com.ravcube.jcube.logger.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
class OrderService {
    private final Logger log;

    OrderService(LoggerFactory factory) {
        this.log = factory.getLogger(OrderService.class);
    }

    void confirm(String id) {
        log.info("Potwierdzono zamówienie {}", id);
    }
}
```

`debug`, `info`, `warn` i `error` przyjmują wzorzec z parametrami. Dla wyjątku użyj przeciążenia `error(message, cause, arguments...)`. `Logger.noop()` zwraca implementację pomijającą wpisy.

Poziomy ustaw w `logging.level` Spring Boot. Unikaj zapisywania tokenów, haseł, nagłówków autoryzacji i pełnych danych biznesowych. Dobieraj poziom do znaczenia zdarzenia i dodawaj identyfikator potrzebny do korelacji.
