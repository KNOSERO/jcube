# Repozytoria i serwis


## Zapis i wyszukiwanie dokumentu

```mermaid
flowchart LR
    A[Aplikacja] --> S[SearchService]
    S --> R[SearchRepository]
    R --> E[(Elasticsearch)]
    E --> I[Odświeżenie indeksu]
    I --> Q[Dokument widoczny w wyszukiwaniu]
```
## Dokument

Oznacz dokument adnotacjami Spring Data Elasticsearch i umieść go w pakiecie aplikacji.

```java
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "orders")
class OrderDocument {
    @Id String id;
    @Field(type = FieldType.Keyword) String status;
    @Field(type = FieldType.Double) Double total;
}
```

Mapowanie indeksu określa, jakie zapytania obsługują pola. Dla tekstu pełnotekstowego użyj odpowiedniego pola typu Text. Dla obiektów używanych w zapytaniach nested skonfiguruj mapowanie Nested.

## Repozytorium i serwis

```java
import com.ravcube.jcube.search.repository.SearchRepository;

interface OrderSearchRepository extends SearchRepository<OrderDocument, String> {}
```

```java
import com.ravcube.jcube.search.service.SearchService;
import org.springframework.stereotype.Service;

@Service
class OrderSearchService extends SearchService<OrderDocument, String> {
    OrderSearchService(OrderSearchRepository repository) { super(repository); }
}
```

Włącz profil `elasticsearch`. Spring Boot automatycznie rejestruje konfigurację Search. Skanowanie repozytoriów korzysta z `ravcube.search.base-packages`. Serwis udostępnia `findById`, `findOne`, `findAll`, `findPage`, `count`, `exists`, `create`, `createAll`, `delete` i `deleteById`.

## Zapis i odczyt

```java
OrderDocument saved = service.create(document);
Optional<OrderDocument> found = service.findById(saved.id);
Page<OrderDocument> page = service.findPage(
        q -> q.term("status", "ACTIVE"), PageRequest.of(0, 20));
```

Zapis deleguje do Spring Data Elasticsearch. Widoczność dokumentu w wyszukiwaniu zależy od odświeżenia indeksu. Zobacz [predykaty](queries.md).
