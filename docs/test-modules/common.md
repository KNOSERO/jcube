# Wspólna infrastruktura

`common` zawiera klasy bazowe obsługi profili testowych, współdzielone kontenery i sieć testową. Pozostałe moduły kontenerowe dołączają go automatycznie.

~~~kotlin
dependencies {
    testImplementation(project(":test:common"))
}
~~~

Użyj bezpośrednio, gdy tworzysz własną integrację testową opartą o `BaseTestcontainerEnvironmentPostProcessor`. Dla gotowych usług wybierz odpowiedni moduł z [katalogu testowego](index.md).
