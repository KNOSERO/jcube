# Historia i przywracanie


## Przywrócenie istniejącej encji

```mermaid
sequenceDiagram
    participant A as Aplikacja
    participant S as AuditedGenericService
    participant E as Envers
    participant D as JPA i baza
    A->>S: restore(id, revisionNumber)
    S->>E: Odczyt rewizji
    E-->>S: Stan historyczny
    S->>D: Odczyt bieżącej encji
    S->>S: Kopiowanie pól biznesowych
    S->>D: Flush zmian
    D-->>E: Nowa rewizja przy zmianie danych
```
## Historia Envers

Gdy encja ma `@Audited` z pakietu `org.hibernate.envers`, dodaj Envers
do zależności kompilacji aplikacji. W Gradle, przy użyciu BOM Spring Boot
zarządzającego wersją Hibernate

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:data")
    implementation("org.hibernate.orm:hibernate-envers")
}
~~~

Użyj `AuditedGenericRepository`. Repozytorium zachowuje operacje
`GenericRepository` i udostępnia metody historii Spring Data `RevisionRepository`.
Oznacz encję adnotacją `org.hibernate.envers.Audited`, aby utworzyć historię jej zmian. W razie potrzeby wyłącz wybrane pola przez `@NotAudited`.

~~~java
import com.ravcube.jcube.data.repository.AuditedGenericRepository;
interface OrderRepository extends AuditedGenericRepository<Order, Long> {}
~~~

~~~java
var history = orders.findRevisions(orderId);
var latest = orders.findLastChangeRevision(orderId);
var revision = orders.findRevision(orderId, revisionNumber);
var page = orders.findRevisions(orderId, pageable);
~~~

Numer rewizji ma typ `Integer` i odpowiada domyślnej encji rewizji Envers.
Metadane rewizji udostępniają typ `INSERT`, `UPDATE` lub `DELETE` oraz czas.
Wersja encji `@Version` i numer rewizji Envers mają odrębne znaczenie.
Odczyt historii wymaga `@Audited` na encji i skonfigurowanych tabel audytu.
Zapytania zbiorcze omijają zdarzenia encji, więc nie tworzą rewizji Envers.

## Serwis historii

Rozszerz `AuditedGenericService` dla encji implementującej `EntityClass<ID>`
i repozytorium rozszerzającego `AuditedGenericRepository`.

~~~java
import com.ravcube.jcube.data.service.AuditedGenericService;
import org.springframework.stereotype.Service;
@Service
class OrderService extends AuditedGenericService<Order, QOrder, Long> {}
~~~

Serwis dziedziczy operacje `GenericService` i udostępnia `findRevisions`,
`findRevision` oraz `findLastChangeRevision`. `findRevisions(id, pageable)`
zwraca stronę rewizji. Spring wstrzykuje repozytorium pasujące do typu encji.

## Przywracanie danych z rewizji

~~~java
Order restored = orderService.restore(orderId, revisionNumber);
Order previous = orderService.restoreLast(orderId);
~~~

`restoreLast(id)` cofa ostatnią zmianę do bezpośrednio poprzedniej rewizji.
Wymaga co najmniej dwóch rewizji. Przywrócenie tworzy kolejną zmianę, więc
ponowne wywołanie może przywrócić stan sprzed cofnięcia.

`restore` pobiera istniejącą encję i kopiuje podstawowe pola biznesowe z rewizji.
Pomija identyfikator, `@Version`, metadane `BaseEntity` i `SoftDeleteEntity`,
pola `@NotAudited`, `@Formula` oraz kolumny `updatable = false`.
Relacje i pola osadzone wymagają osobnej obsługi w serwisie aplikacji.

Operacja działa w transakcji. Zmienione dane podlegają zwykłej kontroli wersji
i tworzą kolejną rewizję Envers. Gdy wartości są identyczne, Hibernate może
pominąć aktualizację. Numer przekazany do `restore` jest numerem rewizji Envers.
Rewizji `DELETE` oraz encji usuniętej przez soft delete nie można przywrócić
tą metodą.
