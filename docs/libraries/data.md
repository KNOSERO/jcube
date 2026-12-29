# Data

Repozytoria JPA, predykaty QueryDSL, widoki Blaze oraz historia Envers.

## Jak zacząć

### Zależności

Dodaj Data i sterownik bazy. JPA, Envers, QueryDSL oraz Blaze są dostępne podczas działania aplikacji. W przykładzie starter JPA, QueryDSL i API Blaze udostępniają także typy używane bezpośrednio w kodzie aplikacji. Wersje JCube ustala [BOM](../index.md).

```kotlin
dependencies {
    implementation("com.ravcube.jcube:data")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.hibernate.orm:hibernate-envers")
    implementation("com.querydsl:querydsl-core:5.1.0")
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:1.6.20")
    runtimeOnly("org.postgresql:postgresql")

    annotationProcessor("com.querydsl:querydsl-apt:5.1.0:jakarta")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")
    annotationProcessor("jakarta.annotation:jakarta.annotation-api")
}
```

### Konfiguracja Spring

Wystarczy standardowa autokonfiguracja Spring Boot. Umieść klasę aplikacji w pakiecie nadrzędnym dla encji, repozytoriów i widoków.

```java
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
class OrdersApplication {}
```

### application.yml

```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/orders}
    username: ${DATABASE_USER}
    password: ${DATABASE_PASSWORD}
ravcube:
  data:
    base-packages: com.example.orders
```

Spring Boot ładuje Data automatycznie po skonfigurowaniu źródła danych i wymaganych klas. Repozytoria i widoki są skanowane w pakietach aplikacji oraz w pakietach podanych w `ravcube.data.base-packages`. Encje spoza pakietów aplikacji obejmij również `@EntityScan`.

Przykład obejmuje PostgreSQL. Publikacja Data z Boot 4 zawiera integrację Blaze dla Hibernate 7.2. Dla Hibernate 6.2 wyklucz tę integrację i dodaj odpowiednią zgodnie z [przewodnikiem Blaze](data/views.md). Konfigurację procesora dla Maven i Kotlin opisuje [generowanie klas Q](data/generation.md).

## Przewodniki

- [Encje, relacje i cykl życia](data/entities.md)
- [Repozytoria i serwisy](data/repositories.md)
- [Predykaty QueryDSL](data/queries.md)
- [Generowanie klas Q](data/generation.md)
- [Widoki Blaze](data/views.md)
- [Audyt, historia i przywracanie](data/auditing.md)
