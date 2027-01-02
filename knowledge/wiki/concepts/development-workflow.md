---
type: concept
title: "Proces rozwoju i dokumentacja"
updated: "2026-12-16"
source_count: 3
tags: [workflow, Gradle, documentation]
---

# Proces rozwoju i dokumentacja

[README](../../../README.md) prowadzi do publicznej dokumentacji, pokazuje
pierwszą zależność i podaje polecenia lokalne dla Windows, Linux i macOS.

## Zmiana biblioteki

Przed edycją sprawdź moduł, istniejące rozszerzenia, publiczne importy i testy.
Najpierw pokaż zamierzoną granicę w zależnościach Gradle, a następnie zmieniaj
kod. Dla bibliotek wykonaj kolejno kontrolę struktury, najwęższe testy i
szersze `check`. Nie kończ zmiany z czerwoną kontrolą granic lub testami.

## Wybór języka

Kod domenowy jest domyślnie w Kotlinie. Java jest właściwa dla bibliotek
integracyjnych Spring, adapterów niskiego poziomu, API wymagających szerokiej
interoperacyjności lub zgodności z istniejącym modułem Java. Uzasadnij wybór
Javy dla nowego zachowania domenowego.

## Moduły Gradle

Używaj dokładnych ścieżek `:lib:*` i `:test:*` z
[`settings.gradle.kts`](../../../settings.gradle.kts). Kontrola struktury
modułów jest dostępna jako `:lib:verifyLibraryStructure` i jest również częścią
`check` bibliotek.

[`lib/build.gradle.kts`](../../../lib/build.gradle.kts) ustawia wspólne
parametry i testy bibliotek. [Kontrola struktury](../../../gradle/library-structure.gradle.kts)
oraz [publikacja Maven](../../../gradle/library-publishing.gradle.kts) mają
osobne skrypty. Skrypt publikacji jest stosowany do bibliotek produkcyjnych. Moduły `test:*`
nie są publikowane.

## Dokumentacja publiczna

Przewodniki są w `docs/`, a nawigacja w `docs-site/sidebars.js`. Biblioteki
opisuj w `docs/libraries/`, a orientację
w `docs/getting-started/`. Przy zmianie strony aktualizuj sidebar. Używaj
rzeczywistych nazw modułów, pakietów, właściwości, endpointów, beanów i zdarzeń.
Strona [Pierwsze kroki](../../../docs/index.md) jest wejściem do instalacji i pierwszego użycia. Publiczny przewodnik opisuje użycie; szczegółowe reguły architektury znajdują
się w [zasadach rozwoju repozytorium](repository-engineering-rules.md). Główny
`AGENTS.md` pozostaje krótkim punktem wejścia.

## Strona Docusaurus

W repozytorium są zadania Gradle `doc-build` i `doc-dev`. Konfiguracja uruchamia
skrypt PowerShell na Windows oraz Bash na pozostałych platformach. Narzędzia
dokumentacji działają w Dockerze lub Podmanie; wynik builda trafia do
`docs-site/build/`. Domyślny port serwera developerskiego to `3000`, można go
zmienić przez `-PdocsPort=...`.
Na Windows skrypt buduje obraz `docs-build` i kopiuje wynik przez `create` oraz
`cp`, co działa także z Podmanem remote. Zobacz [skrypt](../../../scripts/docs.ps1).

Wersja Mermaid jest przypięta w [package.json](../../../docs-site/package.json),
a zależności instalowane przez `npm ci` z
[pliku blokady](../../../docs-site/package-lock.json). Konfiguracja ładuje
`d3-transition` przed użyciem diagramów. Ręczny workflow buduje stronę
z wybranego brancha, zapisuje wynik na branchu `documentation` i wdraża go
w GitHub Pages w środowisku `github-pages`.

## GitHub Actions

[CI](../../../.github/workflows/ci.yml) uruchamia `check` na PR-ach
na Javie 21 dla dwóch par Spring Boot i Cloud. Sprawdza też opublikowany
BOM JCube w niezależnych projektach Gradle i Maven. Testy integracyjne korzystają z Dockera
dostępnego na runnerze Ubuntu.
Podsumowanie przebiegu zawiera wynik `check` oraz liczbę testów zaliczonych,
niezaliczonych i pominiętych z raportów JUnit XML.
Skrypt [Gradle w CI](../../../scripts/ci-gradle.sh) ponawia build maksymalnie
trzy razy po odpowiedzi serwera 429, 502, 503 lub 504. Pozostałe błędy kończą
zadanie od razu.

CI uruchamia wersje Springa na osobnych runnerach. Każdy build używa
`--parallel --max-workers=4 --build-cache`. Publikacja GitHub Packages używa
limitu 8 workerów.

[Workflow wydania](../../../.github/workflows/release.yml) tworzy tag i wydanie
GitHub po scaleniu PR do lub z `release/MAJOR.MINOR.PATCH` w tym samym
repozytorium. Przy scaleniu do `release` wersja pochodzi z gałęzi docelowej,
a przy scaleniu z `release` z gałęzi źródłowej. Nowy tag wskazuje commit scalenia.
Przy scaleniu `release` do `master` istniejący tag jest promowany, gdy zawartość
drzewa scalenia odpowiada otagowanemu commitowi źródłowemu. Gdy zawartość się
różni lub tag źródłowy jest niedostępny, powstaje nowy tag scalenia.
Skrypt zwiększa PATCH w danej parze MAJOR.MINOR. Dla `release/3.8.0`
i istniejącego `v3.8.1` tworzy `v3.8.2`.

Scalenie do `master` tworzy wydanie oznaczone Latest. Scalenie do innej
gałęzi tworzy GitHub Pre-release. Oba używają tagów w tym samym formacie
i wygenerowanych informacji o zmianach. Ponowienie pomija istniejące wydanie
lub promuje pre-release do Latest, gdy ten sam tag trafia do `master`.

Trzy workflow uruchamia się ręcznie w Actions

1. [Dokumentacja](../../../.github/workflows/documentation.yml) buduje wybrany
   branch, zapisuje statyczną stronę na branchu `documentation` i wdraża ją
   pod adresem [jcube.ravcube.com](https://jcube.ravcube.com).
2. [GitHub Packages](../../../.github/workflows/github-packages.yml) przyjmuje
   tag, buduje jego commit, publikuje pakiety i zapisuje artefakt Maven Central.
3. [Maven Central](../../../.github/workflows/maven-central.yml) przyjmuje tag,
   pobiera artefakt z udanego przebiegu GitHub Packages dla tego commita,
   podpisuje pliki i wysyła je do Central Portal bez uruchamiania Gradle.

GitHub Pages wymaga ustawienia źródła GitHub Actions i domeny niestandardowej
`jcube.ravcube.com` w ustawieniach Pages repozytorium. W DNS ustaw rekord CNAME
`jcube` wskazujący na `knosero.github.io`. GitHub opisuje konfigurację w
[przewodniku domen](https://docs.github.com/en/pages/configuring-a-custom-domain-for-your-github-pages-site/managing-a-custom-domain-for-your-github-pages-site).

Wersja Maven odpowiada tagowi bez prefiksu `v`. Artefakty Actions mają
ograniczony czas przechowywania. Po wygaśnięciu trzeba ponownie przygotować
artefakt w workflow GitHub Packages. Przed ponowieniem publikacji Central
sprawdź stan wdrożenia w portalu.

Biblioteki produkcyjne mają współrzędne Maven
`com.ravcube.jcube:<nazwa-biblioteki>`. Pakiety kodu zaczynają się od
`com.ravcube.jcube.<nazwa>`. BOM ma współrzędne
`com.ravcube.jcube:bom:<wersja>`. Tag wypchnięty ręcznie nie uruchamia publikacji.

Publikacja GitHub ponawia zadania po wybranych błędach sieciowych. Po błędzie
wysyłania do Central sprawdź stan wdrożenia w portalu przed ponowieniem.

Pakiety kodu bibliotek i modułów testowych zaczynają się od
`com.ravcube.jcube`. Zmiana przestrzeni nazw wymaga aktualizacji importów oraz
metadanych Spring i konfiguracji zaufanych pakietów Kafka.

Konfiguracja konsumenta Maven znajduje się w
[Getting Started](../../../docs/index.md). Publikację do Central
konfiguruje [skrypt Gradle](../../../gradle/central-publishing.gradle).
W ustawieniach GitHub Actions dodaj sekrety `MAVEN_CENTRAL_USERNAME` i
`MAVEN_CENTRAL_PASSWORD` z tokenu Central Portal oraz `MAVEN_SIGNING_KEY`
z prywatnym kluczem GPG w formacie ASCII i `MAVEN_SIGNING_PASSWORD` z hasłem
klucza (może być puste). Przestrzeń `com.ravcube` musi być zweryfikowana w
Central Portal, a klucz publiczny udostępniony do weryfikacji podpisów.
Po błędzie publikacji sprawdź stan wdrożenia w Central Portal przed ponowieniem
zadania. Opublikowanych wersji nie można nadpisać.
Publikacja do GitHub Packages wymaga
`packages: write` dla tokenu workflow. Lokalną publikację można zweryfikować
przez `publishToMavenLocal` z parametrem `-PreleaseVersion=1.2.3`.

Workflow dokumentacji nie publikuje do GitHub Pages. Wybór źródłowego brancha
odbywa się w menu uruchamiania GitHub Actions. Branch `documentation` zawiera
wynik budowania Docusaurusa.

## Źródła

- [Pełne zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Główny punkt wejścia](../../../AGENTS.md)
- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [`build.gradle.kts`](../../../build.gradle.kts)
- [Dokumentacja i konfiguracja Docusaurusa](../../../docs-site/sidebars.js)
- [Getting Started](../../../docs/index.md)
