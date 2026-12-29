# Encje i cykl życia


## Dziedziczenie klas bazowych

```mermaid
classDiagram
    BaseEntity <|-- VersionedEntity
    BaseEntity <|-- SoftDeleteEntity
    SoftDeleteEntity <|-- SoftVersionedEntity
    class BaseEntity {
      createdAt
      createdBy
      updatedAt
      updatedBy
    }
    class VersionedEntity {
      version
    }
    class SoftDeleteEntity {
      softDeleted
      deletedAt
      deletedBy
    }
    class SoftVersionedEntity {
      version
    }
```
Data udostępnia klasy bazowe oraz kontrakt identyfikatora. Encja aplikacji wybiera potrzebne zachowanie i definiuje własne ID.

## Klasy bazowe


`BaseEntity` przechowuje `createdAt`, `createdBy`, `updatedAt` i `updatedBy`. Daty mają typ `Instant`, autorzy `String`. Klasa jest mapowanym nadtypem i udostępnia gettery. `@PrePersist` ustawia daty utworzenia i aktualizacji. `@PreUpdate` odświeża datę aktualizacji. Repozytorium Data wywołuje również `markUpdated()` przy zapisie encji, aby zmienić czas nawet przy niezmienionych pozostałych polach.

`VersionedEntity` i `SoftVersionedEntity` mają pole `@Version Long version`. Hibernate używa go do optymistycznej kontroli współbieżności. Konflikt wersji wymaga ponownego odczytu i decyzji aplikacji o ponowieniu operacji. `EntityClass<ID>` udostępnia `getId()` i jest wymagany przez serwisy Data. Przykład encji znajdziesz w [repozytoriach](repositories.md).

## Relacje JPA

Adnotacje relacji pochodzą z `jakarta.persistence` i są dostępne przez starter JPA.
W przykładzie obie encje dziedziczą po `SoftVersionedEntity` i implementują
`EntityClass<Long>`. Dzięki `@Audited` Envers zapisuje historię obu encji.

```java
import com.ravcube.jcube.data.entity.EntityClass;
import com.ravcube.jcube.data.entity.SoftVersionedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.envers.Audited;

@Entity
@Audited
class Purchase extends SoftVersionedEntity implements EntityClass<Long> {
    @Id
    private Long id;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseLine> lines = new ArrayList<>();

    protected Purchase() {}

    Purchase(Long id) {
        this.id = id;
    }

    @Override
    public Long getId() {
        return id;
    }

    void addLine(PurchaseLine line) {
        lines.add(line);
        line.attachTo(this);
    }
}

@Entity
@Audited
class PurchaseLine extends SoftVersionedEntity implements EntityClass<Long> {
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Purchase purchase;

    protected PurchaseLine() {}

    PurchaseLine(Long id) {
        this.id = id;
    }

    @Override
    public Long getId() {
        return id;
    }

    void attachTo(Purchase purchase) {
        this.purchase = purchase;
    }
}
```

Strona z `@ManyToOne` jest właścicielem klucza obcego w tym przykładzie. `mappedBy` wskazuje nazwę pola właściciela. Utrzymuj obie strony relacji w zgodnym stanie w kodzie aplikacji. ID w przykładzie nadaje aplikacja. Przy generowaniu przez bazę skonfiguruj `@GeneratedValue`.

`CascadeType.PERSIST` przekazuje zapis nowej encji, `MERGE` scalanie, `REMOVE` usuwanie, `REFRESH` odświeżanie, a `DETACH` odłączenie. `ALL` obejmuje wszystkie te operacje. `orphanRemoval` usuwa odłączone elementy relacji, gdy ich cykl życia należy do właściciela. Dobierz kaskady do własności danych. Strategię pobierania ustawiaj zgodnie z potrzebami zapytania i uważaj na dodatkowe odczyty relacji.

## Miękkie usuwanie

```mermaid
sequenceDiagram
    participant A as Aplikacja
    participant H as Hibernate i integrator
    participant D as Baza danych
    A->>H: remove lub repository.delete
    H->>H: Ustawienie deletedAt i deletedBy
    opt SoftVersionedEntity
        H->>D: Wymuszenie zwiększenia wersji
    end
    H->>D: Oznaczenie soft_deleted
    A->>H: Zwykły odczyt
    H->>D: Zapytanie z filtrem soft delete
    D-->>A: Tylko nieusunięte rekordy
```

`SoftDeleteEntity` używa Hibernate `@SoftDelete` z kolumną `soft_deleted`. Wywołanie `remove` lub `repository.delete` oznacza rekord jako usunięty. Hibernate filtruje go przy zwykłych odczytach. Pole `softDeleted` jest tylko do odczytu. Integrator zapisuje `deletedAt` i `deletedBy` przed usunięciem.

Dla `SoftVersionedEntity` integrator wymusza zwiększenie wersji przez `PESSIMISTIC_FORCE_INCREMENT`. Operacja wymaga blokady wiersza i dodatkowego zapisu. Zapytania natywne omijają filtr Hibernate. Zapytania zbiorcze JPQL i SQL omijają callbacki oraz integrator. Metody wsadowe usuwania repozytorium Data dla encji miękko usuwanych wykonują usuwanie pojedynczych encji.

## Autor audytu

Zarejestruj jeden bean `AuditorAware<String>`, jeśli chcesz zapisywać autora operacji. Źródło autora wybiera aplikacja.

```java
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

@Configuration
class AuditConfiguration {
    @Bean
    AuditorAware<String> auditorAware() {
        return () -> Optional.of("system");
    }
}
```

Spring Data ustawia `createdBy` i `updatedBy` przy tworzeniu, a `updatedBy` przy aktualizacji. Integrator usuwania pobiera autora z tego samego mechanizmu. Brak autora pozostawia pole puste. Usuwanie nie wywołuje zwykłego `@PreUpdate`, więc nie odświeża automatycznie pól aktualizacji.

## Historia

Adnotację Hibernate `@Audited` umieść na konkretnej encji, której historię chcesz zachować. Klasy bazowe nie włączają historii automatycznie. Przeczytaj [historia i przywracanie](auditing.md), aby skonfigurować repozytorium rewizji.
