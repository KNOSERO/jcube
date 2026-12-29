# Subskrypcja SSE


## Cykl subskrypcji

```mermaid
sequenceDiagram
    participant C as Klient
    participant S as Stream
    participant R as Rejestr subskrypcji
    C->>S: GET /streams/orders/42
    S->>R: Rejestracja subskrypcji
    S-->>C: Otwarte połączenie SSE
    R-->>S: Sygnał dla orders/42
    S-->>C: event refresh
    C->>C: Pobranie aktualnego stanu z API
    C->>S: Zamknięcie połączenia
    S->>R: Usunięcie subskrypcji
```
Otwórz połączenie dla jednego zasobu przez `/streams/{resourceName}/{resourceId}` albo dla wielu identyfikatorów przez `/streams/{resourceName}?ids=1,2`.

~~~javascript
const stream = new EventSource("/streams/orders/42");
stream.addEventListener("refresh", async event => {
    const { resourceId } = JSON.parse(event.data);
    const response = await fetch("/orders/" + encodeURIComponent(resourceId));
    if (response.ok) renderOrder(await response.json());
});
// Po opuszczeniu widoku wywołaj stream.close()
~~~

Adres subskrypcji określa nazwę zasobu. Dane zdarzenia SSE zawierają identyfikator i wersję. Po ponownym połączeniu pobierz aktualny stan z API, ponieważ sygnał mógł zostać pominięty. Zabezpiecz endpoint zgodnie z uprawnieniami użytkownika w aplikacji.

Natywny `EventSource` nie pozwala ustawić własnego nagłówka Authorization. Przy JWT w nagłówku użyj klienta obsługującego strumień przez `fetch` albo odpowiednio zabezpieczonego mechanizmu sesji. Sprawdzaj uprawnienia do każdego subskrybowanego zasobu.

[Zgłaszanie odświeżenia](refresh.md) pokazuje, jak aplikacja wysyła sygnał przez Pub/Sub do Stream.
