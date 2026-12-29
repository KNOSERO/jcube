# Widoki Blaze

Widoki pobierają wybrane pola encji. Konfiguracja Data rejestruje je wraz z repozytoriami.

## Zależności wykonawcze

Dla Boot 4 i Hibernate 7.2 dodaj implementacje Blaze. Wersję dopasuj do API Blaze.

```kotlin
dependencies {
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-integration-entity-view-spring-6.0:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-core-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-entity-view-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-7.2:1.6.20")
    runtimeOnly("org.springframework:spring-aspects")
}
```

Dla Hibernate 6.2 wybierz integrację `blaze-persistence-integration-hibernate-6.2`. Dobieraj integrację do rzeczywistej wersji Hibernate w aplikacji.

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
