# Data

Repozytoria JPA, predykaty QueryDSL, widoki Blaze oraz historia Envers.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:data")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.hibernate.orm:hibernate-envers")
    implementation("org.springframework.data:spring-data-envers")
    implementation("com.querydsl:querydsl-core:5.1.0")
    implementation("com.querydsl:querydsl-jpa:5.1.0:jakarta")
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-integration-entity-view-spring-6.0:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-core-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-entity-view-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-7.2:1.6.20")
    runtimeOnly("org.springframework:spring-aspects")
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

Przykład obejmuje PostgreSQL i Blaze dla Hibernate 7.2. Dla innej bazy zmień sterownik, a dla Hibernate 6.2 wybierz odpowiednią [integrację Blaze](data/views.md). Konfigurację procesora dla Maven i Kotlin opisuje [generowanie klas Q](data/generation.md).

## Przewodniki

- [Encje, relacje i cykl życia](data/entities.md)
- [Repozytoria i serwisy](data/repositories.md)
- [Predykaty QueryDSL](data/queries.md)
- [Generowanie klas Q](data/generation.md)
- [Widoki Blaze](data/views.md)
- [Audyt, historia i przywracanie](data/auditing.md)
