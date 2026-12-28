# Data

Ułatwia tworzenie repozytoriów JPA, zapytań QueryDSL i widoków Blaze Entity Views.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:data")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>data</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.data.config.BlazeConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(BlazeConfig.class)
class DataConfiguration {}
~~~

Ustaw pakiet zawierający repozytoria i widoki aplikacji.

~~~yaml
ravcube:
  data:
    base-packages: com.example.orders
~~~

Skonfiguruj źródło danych Spring Boot. Encja może implementować `EntityClass<ID>`, jeśli chcesz korzystać z `GenericService`.
`EntityClass` udostępnia wyłącznie `getId()`. Identyfikator nadawany przez
aplikację przekaż w konstruktorze encji. JPA może użyć chronionego konstruktora
bezargumentowego i zapisać stan bezpośrednio w polach.

Jeśli potrzebujesz również danych audytowych, rozszerz `BaseEntity`.
Klasa zawiera `createdAt`, `createdBy`, `updatedAt` i `updatedBy`.
Pola audytu mają publiczne gettery i nie mają publicznych setterów. Daty mają
typ `Instant`, a autorzy `String`.
Identyfikator definiuje samodzielnie encja potomna, jeśli go potrzebuje.

~~~java
import com.ravcube.jcube.data.entity.BaseEntity;
abstract class OrderAudit extends BaseEntity {}
~~~

`BaseEntity` jest klasą `@MappedSuperclass`. `@PrePersist` ustawia obie daty,
a `@PreUpdate` odświeża `updatedAt`. `markUpdated()` ustawia bieżący czas bez
możliwości podania daty.
Repozytoria skonfigurowane przez `BlazeConfig` ustawiają `updatedAt` przy każdym
`save`, także gdy pozostałe pola są niezmienione. Bezpośrednie operacje JPA
korzystają z `@PreUpdate` przy aktualizacji encji. Zapytania zbiorcze omijają
callbacki encji.
Encja JPA musi mieć własne mapowanie identyfikatora. Aby korzystać z
`GenericService`, encja powinna też implementować `EntityClass<ID>`.

## Wersjonowanie i miękkie usuwanie

~~~text
BaseEntity
├── VersionedEntity
└── SoftDeleteEntity
    └── SoftVersionedEntity
~~~

`VersionedEntity` i `SoftVersionedEntity` mają pole `@Version Long version`.
Przy usunięciu `SoftVersionedEntity` integrator Hibernate zwiększa wersję przed
miękkim usunięciem przez `PESSIMISTIC_FORCE_INCREMENT`. Wymaga to dodatkowego
zapisu i blokady wiersza. Samo zwiększenie pola w `@PreRemove` nie zapisuje
nowej wersji w bazie.
`SoftDeleteEntity` używa `@SoftDelete(columnName = "soft_deleted")` Hibernate.
Wywołanie `remove()` lub `repository.delete()` oznacza rekord jako usunięty.
Hibernate filtruje takie rekordy podczas odczytu. Flaga `softDeleted` jest
mapowana tylko do odczytu.

Integrator zapisuje `deletedAt` oraz `deletedBy` przed usunięciem. Autor pochodzi
z `AuditorAware<String>` i pozostaje `null`, gdy brak dostawcy lub autora.
Natywne usunięcie nie uzupełnia `updatedAt` ani `updatedBy` przez `@PreUpdate`.
Zapytania natywne omijają filtr Hibernate.

Metody `deleteAllInBatch` i `deleteAllByIdInBatch` repozytorium Data wykonują
dla encji soft delete usuwanie pojedynczych encji, aby zapisać metadane.
Bezpośrednie zbiorcze zapytania JPQL i SQL omijają integrator.

Historię włącz przez `@Audited` na konkretnej encji, niezależnie od wyboru
klasy bazowej. Envers zapisuje zmiany w tabeli `*_AUD`, a usunięcie jako rewizję
`DEL`. Hibernate domyślnie pomija pole `@Version` w historii. Zapytania zbiorcze
omijają zdarzenia encji, więc Envers nie zapisuje ich historii.

## Autor audytu

`BlazeConfig` włącza audyt Spring Data JPA. Zarejestruj jeden bean
`AuditorAware<String>`, aby dostarczać bieżącego autora. Przykład dla operacji
systemowych

~~~java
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
~~~

Implementacja może odczytywać autora z dowolnego kontekstu aplikacji.
Przy tworzeniu encji ustawiane są `createdBy` i `updatedBy`, a przy aktualizacji
tylko `updatedBy`. Gdy dostawca zwróci `Optional.empty()`, audytor nie zmienia
pól autorów. Konfiguracja nie wymaga Spring Security.

## Repozytorium

~~~java
import com.ravcube.jcube.data.repository.GenericRepository;

interface OrderRepository extends GenericRepository<Order, Long> {}
~~~

Repozytorium dziedziczy operacje Spring Data JPA i obsługę predykatów QueryDSL. `Order` jest encją JPA aplikacji.

## Historia Envers

Gdy encja ma `@Audited`, użyj `AuditedGenericRepository`. Zachowuje operacje
`GenericRepository` i udostępnia metody historii Spring Data `RevisionRepository`.

~~~java
import com.ravcube.jcube.data.repository.AuditedGenericRepository;
import java.util.UUID;

interface OrderRepository extends AuditedGenericRepository<Order, UUID> {}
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
import java.util.UUID;

@Service
class OrderService extends AuditedGenericService<Order, QOrder, UUID> {}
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

## Więcej

- [Zapytania i serwis](data/queries.md)
- [Widoki i zależności Hibernate](data/views.md)

## Testy integracyjne

- [PostgreSQL w testach](../test-modules/postgresql.md)
