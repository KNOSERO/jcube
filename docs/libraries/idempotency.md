# Idempotency

Chroni operacje HTTP przed ponownym wykonaniem z tym samym kluczem.

Pakiet biblioteki [Security](security.md).

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:security")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>security</artifactId>
</dependency>
~~~

</details>

Dodaj `io.github.josipmusa:idempotency-spring-boot-starter:0.2.0` i
`io.github.josipmusa:idempotency-inmemory:0.2.0` oraz starter Spring Boot Web.
Pełna lista zależności znajduje się w [Security](security.md).

## Użycie

Konfiguracja Spring Boot włącza obsługę adnotacji automatycznie.

~~~java
import io.github.josipmusa.idempotency.spring.web.Idempotent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Idempotent(ttl = "PT1H")
@PostMapping("/payments")
PaymentResponse create(@RequestBody PaymentRequest request) {
    return paymentService.create(request);
}
~~~

Klient przekazuje nagłówek `Idempotency-Key`. Ponowienie z tym samym kluczem i treścią może zwrócić zapisaną odpowiedź. Bez beana `CacheStore` dane są lokalne. Aby go użyć, skonfiguruj [Cache](cache.md) i dodaj jego artefakt do zależności aplikacji. Dla wielu instancji skonfiguruj Redis.
