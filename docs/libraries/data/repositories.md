# Repozytoria i serwisy


## Odczyt przez serwis Data

```mermaid
flowchart LR
    A[Wywołanie aplikacji] --> S[GenericService]
    S --> R[GenericRepository]
    R --> J[Spring Data JPA i QueryDSL]
    J --> D[(Baza danych)]
    D --> J
    J --> R
    R --> S
    S --> A
```
## Encja

```java
import com.ravcube.jcube.data.entity.SoftVersionedEntity;
import com.ravcube.jcube.data.entity.EntityClass;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class Order extends SoftVersionedEntity implements EntityClass<Long> {
    @Id
    private Long id;
    private boolean paid;

    protected Order() {}

    Order(Long id) { this.id = id; }

    public Long getId() { return id; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}
```

ID przekazujesz w konstruktorze. Dla ID generowanego przez bazę skonfiguruj `@GeneratedValue`. Encje opisuje [cykl życia](entities.md).

## Repozytorium

```java
import com.ravcube.jcube.data.repository.GenericRepository;

interface OrderRepository extends GenericRepository<Order, Long> {}
```

Repozytorium dziedziczy `JpaRepository`, `QuerydslPredicateExecutor`, obsługę wiązania QueryDSL oraz operacje widoków. Spring rejestruje je w pakietach aplikacji i `ravcube.data.base-packages`.

## Serwis

```java
import com.ravcube.jcube.data.service.GenericService;
import org.springframework.stereotype.Service;

@Service
class OrderService extends GenericService<Order, QOrder, Long> {}
```

Typy parametrów wskazują encję, wygenerowaną klasę Q i identyfikator. Serwis udostępnia `findOne`, `findAll`, `findPage`, `count`, `exists`, `create` i `delete`. Dla historii użyj [AuditedGenericService](auditing.md).

Zobacz [generowanie Q](generation.md) i [predykaty](queries.md).
