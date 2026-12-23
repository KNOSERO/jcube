<div align="center">

# JCube

**Modułowe biblioteki dla aplikacji Spring Boot**

Cache, dane, zdarzenia, wyszukiwanie i SSE w jednym zestawie bibliotek.

[**Dokumentacja**](docs/index.md) · [Pierwsze kroki](docs/getting-started/index.md) · [Biblioteki](docs/getting-started/project-map.md) · [Tagi](https://github.com/KNOSERO/jcube/tags)

[![CI](https://github.com/KNOSERO/jcube/actions/workflows/ci.yml/badge.svg)](https://github.com/KNOSERO/jcube/actions/workflows/ci.yml)
[![Tag wydania](https://github.com/KNOSERO/jcube/actions/workflows/release.yml/badge.svg)](https://github.com/KNOSERO/jcube/actions/workflows/release.yml)
[![Maven](https://badges.mvnrepository.com/badge/com.ravcube.jcube/bom/badge.svg?label=Maven&color=green)](https://mvnrepository.com/artifact/com.ravcube.jcube/bom)
[![Licencja PolyForm Noncommercial](https://img.shields.io/badge/licencja-PolyForm%20Noncommercial-blue.svg)](LICENSE)

</div>

## Szybki start

JCube wymaga JDK 21. Dodaj BOM i wybraną bibliotekę do aplikacji Spring Boot.

~~~kotlin
dependencies {
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
}
~~~

Zastąp `1.2.3` wersją wydania JCube. Publikacja do GitHub Packages i Maven Central wymaga ręcznego uruchomienia workflow. Konfigurację dostępu znajdziesz w [instrukcji instalacji](docs/getting-started/index.md).

Następnie zaimportuj konfigurację biblioteki w Spring.

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CacheApiConfiguration.class)
class JcubeConfiguration {}
~~~

[Przykład użycia Cache](docs/libraries/cache.md) pokazuje też konfigurację Redis.

## Biblioteki

| Potrzeba | Przewodnik |
| --- | --- |
| Repozytoria i widoki JPA | [Data](docs/libraries/data.md) |
| Cache lokalny i Redis | [Cache](docs/libraries/cache.md) |
| Zdarzenia, Kafka i trwała publikacja | [Event](docs/libraries/event.md) · [Outbox](docs/libraries/outbox.md) |
| Wyszukiwanie w Elasticsearch | [Search](docs/libraries/search.md) |
| SSE i komunikacja między instancjami | [Stream](docs/libraries/stream.md) · [Pub/Sub](docs/libraries/pubsub.md) |
| Logowanie i ochrona przed duplikatami | [Logger](docs/libraries/logger.md) · [Idempotency](docs/libraries/idempotency.md) |
| Bezpieczeństwo i wykrywanie usług | [Security](docs/libraries/security.md) · [Eureka](docs/libraries/eureka.md) |
| Odporność integracji | [Fault Tolerance](docs/libraries/fault-tolerance.md) |
| Testy z kontenerami | [Moduły testowe](docs/test-modules/index.md) |

Więcej informacji o profilach i wspieranych wersjach znajdziesz w [przewodniku konfiguracji](docs/getting-started/configuration.md) i [macierzy Spring](docs/getting-started/versions.md).

## Uruchomienie lokalne

Potrzebujesz JDK 21 oraz działającego Dockera lub Podmana do testów integracyjnych i dokumentacji.

### Windows · PowerShell

~~~powershell
.\gradlew.bat check
.\gradlew.bat doc-dev
~~~

### Linux i macOS

~~~bash
./gradlew check
./gradlew doc-dev
~~~

Dokumentacja lokalna jest dostępna pod adresem [http://127.0.0.1:3000](http://127.0.0.1:3000).

### Pozostałe polecenia

| Zadanie | Windows | Linux i macOS |
| --- | --- | --- |
| Zbuduj biblioteki | `.\gradlew.bat assemble` | `./gradlew assemble` |
| Sprawdź strukturę bibliotek | `.\gradlew.bat :lib:verifyLibraryStructure` | `./gradlew :lib:verifyLibraryStructure` |
| Zbuduj dokumentację | `.\gradlew.bat doc-build` | `./gradlew doc-build` |

Wynik budowy dokumentacji znajdziesz w `docs-site/build/`.

## Struktura repozytorium

- [lib](lib) — biblioteki produkcyjne.
- [bom](bom) — wspólne wersje artefaktów JCube.
- [test](test) — publikowane moduły testowe.
- [docs](docs) — źródła dokumentacji publicznej.
- [knowledge](knowledge/wiki/index.md) — szczegóły techniczne i decyzje projektowe.

## Licencja

Projekt jest udostępniany na licencji [PolyForm Noncommercial 1.0.0](LICENSE).
Użycie komercyjne wymaga osobnej zgody właściciela praw. Wcześniejsze wersje
udostępnione na MIT pozostają dostępne na warunkach MIT.
