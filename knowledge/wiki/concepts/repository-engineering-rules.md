---
type: policy
title: "Zasady rozwoju repozytorium"
updated: "2026-12-13"
tags: [engineering, policy, repository]
---

# Zasady rozwoju repozytorium

Ta strona zawiera szczegółowe reguły projektowe przeniesione z głównego
`AGENTS.md`. Główny plik pozostaje krótkim punktem wejścia i wymaga zapoznania
się z tą stroną przed zmianami kodu lub testów.

## Zasady ogólne

- Stosuj KISS: wybieraj proste, jawne rozwiązania.
- Usuwaj istotne duplikacje, ale nie twórz abstrakcji, zanim nie ustali się
  stabilny wzorzec.
- Stosuj SOLID, gdy poprawia to utrzymywalność, testowalność lub granice.
- Przed nową implementacją sprawdź istniejące moduły, adaptery, utilities i
  punkty rozszerzeń. Rozwijaj istniejące rozwiązanie, jeśli pasuje do nowego
  przypadku; nie refaktoryzuj niezwiązanego kodu.
- Utrzymuj małe, przewidywalne publiczne API. Preferuj kompozycję nad
  dziedziczeniem, chyba że dziedziczenie jest istniejącym punktem rozszerzeń.
- Zachowuj układ modułów i konwencje projektu.

## Domena i warstwy

Modeluj reguły biznesowe w domenie, a dopiero później adaptuj je do Spring,
persistence, HTTP, Kafka, Redis, Keycloak lub SSE. Kontrolery i adaptery
mają tłumaczyć wejście i delegować; nie powinny przejmować polityk biznesowych.

- **Domena:** reguły, decyzje, polityki i obiekty wartości.
- **Aplikacja:** orkiestracja przypadków użycia.
- **Adapter:** integracja transportu lub infrastruktury.
- **Kontrakt biblioteki:** stabilne API używane przez moduły konsumenckie.

## Granice modułów

Każda biblioteka ma jeden projekt Gradle w `lib/<nazwa>` i publikuje jeden
JAR jako `com.ravcube.jcube:<nazwa>`. Źródła umieszczaj w `src/main`, a testy
w `src/test`. Dobieraj pakiety do odpowiedzialności. Podział na osobne moduły
api, core i common nie jest wymagany.

Publiczne kontrakty i konfiguracje Spring zachowuj jako stabilne API.
Implementacje ukrywaj przez widoczność pakietową, gdy współpraca klas na to pozwala.
Java egzekwuje tę widoczność w obrębie pakietu.

W bibliotekach `lib/` stosuj `implementation(...)` dla wymaganych zależności
produkcyjnych oraz `runtimeOnly(...)` dla implementacji potrzebnych wyłącznie
w czasie działania. `compileOnly(...)` zachowuj dla opcjonalnych integracji
lub zależności dostarczanych przez aplikację. Nie używaj `api(...)` w bibliotekach
JCube. Konsument dodaje bezpośrednio typy używane w swoim kodzie. Opisuj
opcjonalne wymagania w przewodniku biblioteki.
Unikaj cykli między bibliotekami. Konsument dodaje potrzebne artefakty i importuje BOM.

### Zmiana biblioteki

1. Sprawdź użycia publicznych typów przed ich przeniesieniem.
2. Zaktualizuj zależności Gradle i testy publicznego zachowania.
3. Uruchom `./gradlew :lib:verifyLibraryStructure`, następnie testy zmienionej
   biblioteki i pełny `check`.
4. Sprawdź POM i metadane Gradle opublikowanej biblioteki.

## Języki

- Kod domenowy domyślnie pisz w Kotlinie.
- Używaj Javy dla integracji Spring, adapterów frameworków niskiego poziomu,
  API o dużej potrzebie interoperacyjności lub zgodności z istniejącymi
  modułami Java.
- Wybór Javy dla nowego zachowania domenowego uzasadnij w zmianie lub
  dokumentacji.
- Kotlin: preferuj niezmienne dane, jawne typy na granicach i czytelną
  nullowalność. Java: preferuj małe klasy i wstrzykiwanie przez konstruktor.

## Testy

- Test jest kontraktem zachowania. Stosuj TDD: czerwony test, minimalna zmiana,
  uproszczenie rozwiązania.
- Sprawdzaj obserwowalne zachowanie przez publiczne granice; nie testuj
  prywatnych metod, pól, kolekcji ani przypadkowej liczby wywołań.
- Nazwy testów krótko opisują wynik, np. `invalidIdsReturnBadRequest`.
  Utrzymuj widoczne Arrange-Act-Assert albo Given-When-Then.
- Odbijaj strukturę pakietów produkcyjnych; stosuj warstwy `domain`,
  `application`, `web`, `event`, `integration` i `support` tylko gdy oznaczają
  rzeczywistą granicę.
- Testy `core` obejmują zachowanie domeny/aplikacji i należący do niego adapter.
  Testy `api` sprawdzają publiczne granice z prawdziwym Spring wiring.
- W testach API, infrastruktury, HTTP, SSE, eventów, messaging, persistence i
  cache nie używaj Mockito/mocków jako ustawienia domyślnego. Preferuj prawdziwe
  beany albo nazwane, deterministyczne fakes na stabilnym porcie aplikacji.
- Testy muszą działać równolegle między klasami. Używaj portów przydzielanych
  przez system i unikalnych identyfikatorów danych. Dla współdzielonego stanu,
  którego nie można odizolować, stosuj `@ResourceLock` z nazwą zasobu.
  Metody jednej klasy domyślnie wykonują się kolejno.
- Dla usług zewnętrznych, takich jak PostgreSQL, Redis, Kafka, Elasticsearch i Keycloak, używaj
  istniejących `test:*` oraz Testcontainers, gdy zachowanie zewnętrznej usługi
  ma znaczenie. Nie twórz atrap kontenerów.
- Dla asynchroniczności czekaj na warunek przez `test:awaitility`; nie używaj
  arbitralnych `Thread.sleep`.
- Wydziel konfigurację kontenerów, aplikacje testowe, klientów HTTP/SSE i
  współdzielone fakes do `support` lub modułów `test:*`.
- Przepływ Stream API sprawdzaj przez realny Spring, granicę transakcji,
  `test:redis`, listener Pub/Sub i SSE: HTTP → notifier → Redis → listener → klient.

## Dokumentacja

Publiczna dokumentacja znajduje się w `docs/` i jest publikowana przez
Docusaurus. Przewodniki bibliotek należą do `docs/libraries/`, orientacja projektu
do `docs/index.md` i `docs/getting-started/`; zmiany
stron wymagają aktualizacji `docs-site/sidebars.js`.

Każda biblioteka ma stronę wejściową z zależnościami, warunkami autokonfiguracji i YAML.
Szczegóły użycia umieszczaj na stronach podrzędnych. Dokumentacja publiczna
koncentruje się na bibliotekach aplikacyjnych.

Przewodniki opisują użycie i zachowanie widoczne dla konsumenta. Wewnętrzne
szczegóły konfiguracji, architektury i testów zapisuj w `knowledge/wiki/`.
Publiczne strony JCube pisz po polsku. Zaczynaj od instalacji i pokazuj krótki
przykład użycia w aplikacji. Dokumentuj wyłącznie zweryfikowane ścieżki Gradle, pakiety,
właściwości, endpointy, beany i nazwy zdarzeń. Diagramy architektury, cyklu
życia i zależności zapisuj jako Mermaid.

Zadania Gradle dokumentacji to `doc-build` i `doc-dev`; wymagają Docker lub
Podman. Build generuje wynik w `docs-site/build/`. Przy zmianie dokumentacji
wykonaj `./gradlew.bat doc-build`, jeśli dostępny jest runtime kontenerowy;
jeśli nie, podaj konkretną przyczynę.

## Spring i integracje

Konfiguracja Spring ma być jawna i skupiona. Preferuj wstrzykiwanie przez
konstruktor, unikaj ukrywania ważnego zachowania w szerokim component scanning.
Adapter tłumaczy dane frameworka i deleguje; domena nie powinna zależeć od
Springa, chyba że biblioteka jest wprost integracją Spring.

## Logowanie

Biblioteki korzystają z kontraktów `Logger` i `LoggerFactory` biblioteki Logger.
`LoggerConfiguration` rejestruje domyślny backend. Nie importuj bezpośrednio
SLF4J, Logback ani Commons Logging do kodu domenowego, aplikacyjnego, Stream lub Event.
Loguj kontekst techniczny i błędy; nie loguj payloadów biznesowych, tokenów,
nagłówków autoryzacyjnych ani pełnych obiektów zdarzeń. Zmiana zachowania
operacyjnego logów wymaga aktualizacji odpowiedniej dokumentacji.

## Granica Stream/Event

- Stream udostępnia kontrakt refreshu i błędy integracji oraz obsługuje
  subskrypcje, routing, limity, cleanup i serializację SSE.
- Pub/Sub zawiera adapter Redis używany przez Stream.
- Refresh między instancjami korzysta z Redis Pub/Sub; `CacheStore` pozostaje
  magazynem klucz-wartość, a Event osobnym mechanizmem zdarzeń.
- Refresh niesie nazwę zasobu, ID i wersję źródłową, bez payloadu biznesowego.
- Kanał Redis jest usługowy i wspólny dla wszystkich podów danej usługi.

## Źródła i powiązania

- [Katalog modułów](module-catalog.md)
- [Granice modułów](module-boundaries.md)
- [Strategia testów](testing-strategy.md)
- [Proces rozwoju](development-workflow.md)
- [Granica Event i Stream](stream-event-boundary.md)
- [Getting Started](../../../docs/index.md)
- [Dokumentacja bibliotek](../../../docs/index.md)
