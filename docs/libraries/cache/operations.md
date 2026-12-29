# Operacje na kluczach


## Zapis warunkowy

```mermaid
flowchart TD
    A[replace: klucz, wartość oczekiwana, nowa] --> B[Odczyt bieżącej wartości]
    B --> C{Zgodna z oczekiwaną?}
    C -->|Nie| D[false]
    C -->|Tak| E[Próba atomowej zamiany]
    E --> F{Zamiana powiodła się?}
    F -->|Tak| G[true]
    F -->|Nie| D
```
`CacheStore` udostępnia odczyt, zapis, usuwanie i operacje warunkowe.

~~~java
cache.put("order:42", "paid", Duration.ofMinutes(5));
Optional<String> status = cache.get("order:42", String.class);

boolean created = cache.putIfAbsent("lock:42", "owner", Duration.ofSeconds(30));
boolean replaced = cache.replace("order:42", "paid", "shipped", Duration.ofMinutes(5));
cache.delete("order:42");
~~~

`putIfAbsent` zwraca informację, czy utworzono wpis. `replace` zmienia wartość, gdy bieżąca odpowiada oczekiwanej. `get` zwraca pusty `Optional`, jeśli wpisu nie ma.
