# Predykaty wyszukiwania

`SearchService` przyjmuje funkcję budującą `Query`. Importuj serwis aplikacji i wywołuj go z funkcją.

## Tekst i wartości

```java
List<OrderDocument> active = service.findAll(q -> q.term("status", "ACTIVE"));
List<OrderDocument> matches = service.findAll(q -> q.match("description", "keyboard"));
```

`term` i `terms` dopasowują wartości dokładne, a `match` i `matchPhrase` analizują tekst zgodnie z mapowaniem. `prefix` i `wildcard` szukają według prefiksu i wzorca. `fuzzy` dopuszcza podobne wartości. `exists` i `notExists` sprawdzają obecność pola. `queryString` przekazuje składnię zapytania Elasticsearch, więc ograniczaj wyrażenia pochodzące od użytkownika.

## Zakresy i łączenie

```java
List<OrderDocument> results = service.findAll(q ->
        q.term("status", "ACTIVE")
         .must(q.between("total", 100.0, 500.0))
         .mustNot(q.term("cancelled", "true")));
```

`gt`, `gte`, `lt` i `lte` przyjmują liczby. `between` obejmuje obie granice. `must` wymaga warunku, `should` tworzy alternatywę zgodnie z regułami bool Elasticsearch, a `mustNot` wyklucza warunek. `not` neguje predykat. `matchAll` wybiera wszystkie dokumenty.

## Obiekty zagnieżdżone

```java
List<OrderDocument> results = service.findAll(q ->
        q.in("lines").term("sku", "ABC"));
```

`in` tworzy zakres nested i kwalifikuje nazwy pól. Dostępne są w nim operacje tekstowe, zakresy, obecność oraz kolejne `in`. W Kotlin wywołaj nazwę ``in`` w znakach odwrotnego apostrofu. `nestedTerm` i `nestedMatch` są skrótami dla pojedynczego warunku.

## Strony

```java
Page<OrderDocument> page = service.findPage(
        q -> q.term("status", "ACTIVE"), PageRequest.of(0, 20));
```

Numer strony zaczyna się od zera. `findOne` zwraca pierwszy znaleziony dokument. Dla licznika i sprawdzenia obecności użyj `count` i `exists`.
