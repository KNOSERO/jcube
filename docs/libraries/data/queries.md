# Predykaty QueryDSL

Po [wygenerowaniu klas Q](generation.md) buduj zapytania z typowanych pól encji. Przykłady zakładają `QOrder.order` z polami `id` i `paid`.

## Serwis

```java
@Service
class OrderService extends GenericService<Order, QOrder, Long> {
    @Transactional
    public void markPaid(Long id) {
        findOne(order -> order.id.eq(id))
                .ifPresent(order -> order.setPaid(true));
    }
}
```

Importuj `com.ravcube.jcube.data.service.GenericService`, `org.springframework.stereotype.Service` i `org.springframework.transaction.annotation.Transactional`. Encja musi implementować `EntityClass<Long>`. Serwis otrzymuje repozytorium przez Spring.

## Filtrowanie

```java
List<Order> unpaid = orders.findAll(order -> order.paid.isFalse());
Optional<Order> one = orders.findOne(order -> order.id.eq(id));
long count = orders.count(order -> order.paid.isFalse());
boolean exists = orders.exists(order -> order.id.eq(id));
List<Order> selected = orders.findAll(order ->
        order.paid.isFalse().or(order.id.eq(id)));
```

Łącz warunki przez `and`, `or` i `not`. Dla tekstu QueryDSL udostępnia między innymi `containsIgnoreCase` i `startsWith`. Wartości porównuj zgodnie z typem pola.

## Stronicowanie i sortowanie

```java
Page<Order> page = orders.findPage(
        order -> order.paid.isFalse(),
        PageRequest.of(0, 20, Sort.by("id").descending()));
Iterable<Order> sorted = orders.findAll(
        order -> order.paid.isTrue(), QOrder.order.id.desc());
```

`PageRequest` i `Sort` pochodzą z `org.springframework.data.domain`. Numer strony zaczyna się od zera. Dla widoków zobacz [Blaze](views.md).

## Zapis i usuwanie

```java
Order saved = orders.create(order);
orders.delete(saved.getId());
```

Zmiany zarządzanej encji wykonuj w transakcji. `create` deleguje do `save`. Usuwanie encji dziedziczącej `SoftDeleteEntity` uruchamia miękkie usunięcie.
