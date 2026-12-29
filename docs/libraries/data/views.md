# Widoki Blaze


## Odczyt wybranych pól

```mermaid
flowchart LR
    A[Predykat QueryDSL i klasa widoku] --> R[Repozytorium Data]
    R --> B[Blaze Entity Views]
    B --> D[(Baza danych)]
    D --> V[Wyniki widoku]
    V --> A
```
Widoki pobierają wybrane pola encji. Konfiguracja Data rejestruje je wraz z repozytoriami.

## Zależności

Data dostarcza implementacje Blaze podczas działania. Jeśli definiujesz własne widoki, dodaj API Blaze do ścieżki kompilacji.

```kotlin
dependencies {
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:1.6.20")
}
```

Dla Hibernate 6.2 wyklucz z zależności Data integrację 7.2 i dodaj `runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-6.2:1.6.20")`. Publikacja zbudowana z Boot 3 zawiera już integrację 6.2.

## Definicja widoku

```java
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Order.class)
interface OrderView {
    @IdMapping Long getId();
    boolean getPaid();
}
```

Umieść widok w skanowanym pakiecie. Dla innych nazw właściwości użyj `@Mapping` Blaze. Widoki mogą zawierać podwidoki i kolekcje, jeśli mapowanie odpowiada modelowi encji.

## Odczyt

```java
Optional<OrderView> one = repository.findOne(QOrder.order.id.eq(id), OrderView.class);
Iterable<OrderView> all = repository.findAll(QOrder.order.paid.isTrue(), OrderView.class);
Page<OrderView> page = repository.findAll(
        QOrder.order.paid.isTrue(), OrderView.class, pageable);
```

Repozytorium musi rozszerzać `GenericRepository`. Dostępne są również warianty sortowania przez Spring `Sort` i QueryDSL `OrderSpecifier`. Serwis Data udostępnia też `findAll(predicateBuilder, OrderView.class)`. Widok odczytowy nie zastępuje zapisu encji.
