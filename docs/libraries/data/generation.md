# Generowanie klas Q

QueryDSL tworzy klasę `QOrder` z encji `Order` podczas kompilacji aplikacji. Klasy Q udostępniają typowane ścieżki pól używane przez serwisy Data.

## Gradle i Java

```kotlin
dependencies {
    implementation("com.querydsl:querydsl-jpa:5.1.0:jakarta")
    annotationProcessor("com.querydsl:querydsl-apt:5.1.0:jakarta")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")
    annotationProcessor("jakarta.annotation:jakarta.annotation-api")
}
```

Uruchom `compileJava`. Gradle zapisuje źródła w `build/generated/sources/annotationProcessor/java/main`. Włącz przetwarzanie adnotacji w IDE.

## Maven

W `maven-compiler-plugin` ustaw ścieżkę procesorów.

```xml
<configuration>
  <annotationProcessorPaths>
    <path>
      <groupId>com.querydsl</groupId>
      <artifactId>querydsl-apt</artifactId>
      <version>5.1.0</version>
      <classifier>jakarta</classifier>
    </path>
    <path>
      <groupId>jakarta.persistence</groupId>
      <artifactId>jakarta.persistence-api</artifactId>
    </path>
    <path>
      <groupId>jakarta.annotation</groupId>
      <artifactId>jakarta.annotation-api</artifactId>
    </path>
  </annotationProcessorPaths>
</configuration>
```

Wersje Jakarta mogą pochodzić z dependency management. Dla encji Kotlin skonfiguruj kapt z tymi samymi procesorami i klasyfikatorem Jakarta. Generowanie Q i rejestracja widoków Blaze odbywają się niezależnie.

Przejdź do [predykatów](queries.md).
