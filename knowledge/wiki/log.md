# Dziennik bazy wiedzy

## [2026-12-18] Cache | Kolizje transakcji Redis

Poprawiono wynik `replace` po odrzuceniu transakcji `WATCH`/`EXEC`.
[Test integracyjny](../../lib/cache/core/src/test/java/com/ravcube/jcube/lib/cache/RedisCacheStoreTest.java)
odtwarza równoczesny zapis i sprawdza zwrócenie `false`.

## [2026-12-17] CI | Ponawianie publikacji Maven

[Workflow wydania](../../.github/workflows/release.yml) ponawia publikację po
timeoutach GitHub Packages i pozwala wskazać istniejący tag ręcznie.

## [2026-12-17] CI | Wydania z gałęzi release

Push do `release/*` tworzy tag, publikuje biblioteki Maven i prerelease.
Merge PR do `master` promuje istniejące wydanie. Starsze wydania nie zastępują
nowszego stabilnego GitHub Release jako `latest`.

## [2026-12-17] Gradle | Domyślny Spring Boot 4.2.0

Zmieniono domyślne wersje Boot i Cloud na 4.2.0 i 2026.0.0. Wybór integracji
Blaze uwzględnia teraz także domyślną wersję z katalogu. CI nadal sprawdza
Boot 3.5.6. [Przewodnik Data](../../docs/libraries/data/views.md) opisuje
dobór integracji Hibernate dla klienta Boot 3.5.

## [2026-12-17] Dokumentacja | Strona startowa README

Rozbudowano [README](../../README.md) o nawigację do GitHub Pages, szybki start,
katalog bibliotek, komendy lokalne i licencję.

## [2026-12-17] CI | Zależności konsumenta Maven

Uzupełniono [POM konsumenta](../../verification/maven-consumer/pom.xml) o
Search i Security. Lokalna publikacja oraz `clean compile` konsumenta
Maven przeszły dla Spring Boot 3.5.6.

## [2026-12-17] Dokumentacja | Maven Central i dostęp do pakietów

Zaktualizowano [instalację](../../docs/index.md) o konfigurację
Maven Central bez tokena. Zachowano instrukcję GitHub Packages dla wydań
publikowanych przez obecny workflow.

## [2026-12-17] Dokumentacja | Komunikacja Event

Dodano [przewodnik komunikacji Event](../../docs/libraries/event/communication.md)
z przepływem lokalnym, Outbox, Debezium, Kafka i obsługą rollback.

## [2026-12-17] Dokumentacja | Metoda RefreshNotifier.publish

Wyeksponowano metodę instancji w [przewodniku Stream](../../docs/libraries/stream.md)
i ujednolicono przykład wywołania w serwisie aplikacji.

## [2026-12-17] Dokumentacja | Odświeżenie Stream przez Pub/Sub

Dodano [przykład zgłaszania odświeżenia](../../docs/libraries/stream/refresh.md)
oraz opis przepływu od transakcji przez Redis do klienta SSE.

## [2026-12-17] Dokumentacja | Przewodniki klientów i publikacja testów

Uporządkowano [dokumentację](../../docs/index.md) według bibliotek i tematów. Dodano konfiguracje API Cache, Search i Security. Moduły testowe są publikowane w GitHub Packages i objęte BOM.

## [2026-12-17] Moduły | Usunięcie lib:common

Usunięto ogólny moduł `lib:common` i nieużywany `UniqueIndex`.
`event:core` nie potrzebował tej zależności. Weryfikacja struktury i `check`
przeszły. Katalog bibliotek opisuje pozostałe moduły `common` wewnątrz rodzin.

## [2026-12-17] CI | Rozwiązywanie wtyczek Gradle

Podany przebieg zatrzymał się na HTTP 429 podczas pobierania BOM wtyczki
Kotlin. [Konfiguracja wtyczek](../../settings.gradle.kts) w GitHub Actions
korzysta najpierw z lustra Maven Central. Gradle uruchomiony z pustym cache
przeszedł etap konfiguracji.

## [2026-12-17] Spring | Zgodność z Boot 4

Dostosowano konfigurację kontenerów, Outbox, Stream i integrację Blaze do
Boot 4. Idempotency4j 0.2 używa dzierżaw zapisywanych w cache. Pełne `check`
przeszło dla Boot 3.5.6, 4.1.3 i 4.2.0. CI korzysta z lustra Maven Central.
Integracja Hibernate w opublikowanej bibliotece
wymaga wyboru odpowiedniej wersji po stronie klienta Boot 4, jak opisano w
[zgodności ze Springiem](concepts/spring-compatibility.md).

## [2026-12-16] CI | Macierz Spring Boot 4

Zastąpiono próby Boot 3.4.0 i 3.4.12 wydaniami 4.1.3 i 4.2.0 z odpowiadającymi
wersjami Cloud. Lokalne `testClasses` dla obu nowych par zatrzymało się na
kompilacji. Migracja kodu do Spring Boot 4 pozostaje do wykonania.

## [2026-12-16] CI | Wyrównanie wersji Testcontainers

Wykryto, że BOM Spring Boot wymuszał rdzeń Testcontainers 1.21.3 przy modułach
2.0.5. Główna konfiguracja wymusza teraz BOM 2.0.5. CI sprawdza dostępność
Dockera, a domyślny cache konfiguracji Gradle jest wyłączony ze względu na
kontrolę struktury projektów. Pełne `check` przeszło lokalnie.

## [2026-12-16] Data | Podział na API, core i common

Kontrakt encji trafił do `data:common`, fabryka Blaze i wykonanie zapytań do
`data:core`, a repozytorium, serwis bazowy i konfiguracja Spring do
`data:api`. Testy PostgreSQL przeniesiono do API. Outbox korzysta z nowej
fasady. Pełne `check` przeszło z jednym workerem po ponowieniu testów
kontenerowych. Lokalna publikacja i kompilacja klientów Gradle oraz Maven
również przeszły.

## [2026-12-16] Gradle | Podział konfiguracji bibliotek

Wydzielono kontrolę struktury i publikację Maven z `lib/build.gradle.kts`.
Lokalna publikacja wszystkich bibliotek, kontrola struktury i klient Gradle
z opublikowanym BOM zakończyły się powodzeniem.

## [2026-12-16] dokumentacja | Przewodniki klientów JCube

Publiczne strony zawierają polskie instrukcje instalacji i pierwszego użycia.
Szczegóły Event, Stream, konfiguracji bibliotek i testów znajdują się w wiki.
Pages korzysta ze ścieżki bazowej repozytorium, a konfiguracja publikacji Maven
odczytuje nazwę repozytorium z GitHub Actions.

## [2026-12-16] pages | Dokumentacja pod ścieżką jcube

Workflow Pages przygotowuje witrynę pod `jcube/` i przekierowanie z katalogu
głównego, gdy nazwa repozytorium jest inna. Dla repozytorium `jcube` publikuje
witrynę bez dodatkowego podkatalogu.

## [2026-12-16] pakiety | Zmieniono przestrzeń nazw na com.ravcube.jcube

Przeniesiono źródła Java i Kotlin oraz zaktualizowano importy, rejestrację
Springa, konfigurację Kafka, grupy Maven i dokumentację. Pełne zadanie
`check` oraz kompilacja testów zakończyły się powodzeniem.

## [2026-12-16] Gradle | BOM JCube i testy zgodności Spring

Uproszczono konfigurację Gradle i katalog wersji. Dodano publikowany BOM JCube,
testy klientów Gradle i Maven oraz macierz Spring Boot/Cloud i ręczny workflow
zgodności. Pełne testy przeszły lokalnie dla Boot 3.4.0, 3.4.12 i 3.5.6.
Szczegóły i ograniczenia zakresu opisuje
[strona zgodności](concepts/spring-compatibility.md).

## [2026-12-16] wydania | Publikacja Maven z tagów

Workflow wydania publikuje moduły bibliotek do GitHub Packages. Lokalna
publikacja wersji 1.2.3 utworzyła 30 POM-ów z wersjami zależności i poprawnymi
odwołaniami do modułów. Sprawdzono plan publikacji GitHub Packages bez wysyłki.
Dokumentacja zbudowała się w etapie Podman `docs-build`. Zadanie `doc-build`
nie może wyeksportować plików przez zdalny Podman z opcją `--output`.

## [2026-12-16] ci | Podsumowanie testów w GitHub Actions

CI zapisuje wynik Gradle i liczby testów z raportów JUnit XML w podsumowaniu
przebiegu. Brak raportów jest sygnalizowany osobno.

## [2026-12-16] ci | Ponawianie błędów serwera zależności

Po odpowiedzi Maven Central 429 workflow CI i wydania ponawiają Gradle
z ograniczonym opóźnieniem. Sprawdzono ponowienie na symulowanej odpowiedzi 429.

## [2026-12-16] ci | Dodano GitHub Actions

CI sprawdza PR-y. Merge do develop lub master tworzy tag, z którego budowane są
JAR-y publikowane w GitHub Release. Zmiany dokumentacji na master uruchamiają
publikację Docusaurus na GitHub Pages.

Lokalnie zweryfikowano `CI=true gradle check`, build wersji, tagowanie,
pakowanie JAR-ów oraz kompilację strony z docelową ścieżką Pages.

## [2026-12-15] funkcja | Outbox rejestruje Debezium Connector

Konfiguracja outboxa rejestruje lub aktualizuje connector przez Kafka Connect
po starcie Spring Boot. Testy commit i rollback korzystają z tej samej rejestracji
i odbierają zdarzenia z Kafki.

## [2026-12-15] testy | Sprawdzono outbox przez Debezium i Kafka

`OutboxKafkaCommitPublisherTest` i `OutboxKafkaRollbackPublisherTest` uruchamiają
PostgreSQL, Kafka i Kafka Connect z Debezium. Testy odbierają wiadomości z topiców
commit i rollback, sprawdzają klucz, payload i nagłówki, a także recovery.
Oba zestawy przeszły: 12 testów bez błędów. Kontrola struktury bibliotek i pełne
`gradle check` również zakończyły się powodzeniem.

## [2026-12-14] testy | Pokryto Stream przez Redis Testcontainers

Dodano testy kontraktu SSE, walidacji i limitów połączeń, routingu per zasób,
transakcyjnego AFTER_COMMIT, rozłączenia klienta oraz broadcastu między dwiema
instancjami Spring. Testy API używają RestAssured do asercji kodów HTTP, a Redis
startuje przez `test:redis` i Testcontainers. Konfiguracja Gradle ustawia adres
VM Podmana dla portów kontenerów na Windowsie. Przy lokalnym uruchomieniu Ryuk
był niedostępny, więc weryfikację wykonano z jego wyłączeniem wyłącznie w
procesie testowym; wspólny moduł zatrzymał Redis przy zamykaniu JVM. Testy
potwierdziły też jawne wiązanie konstruktora `StreamRegistry`,
nazwy parametrów ścieżki kontrolera i początkowy komentarz SSE wymuszający wysłanie
nagłówków od razu po subskrypcji.

## [2026-12-13] setup | Utworzono schemat wiki projektu

- Dodano reguły obsługi źródeł, indeks i stronę orientacyjną.
- Oryginalne źródła należy dodawać do `knowledge/sources/inbox/`.

## [2026-12-13] ingest | Zaimportowano wzorzec osobistej bazy wiedzy LLM

- Zachowano oryginalny tekst w `knowledge/sources/inbox/`.
- Dodano notatkę źródłową, syntezę, pojęcia, pytania projektowe i linki w indeksie.
- Ustawiono temat bazy zgodnie ze źródłem; zastąpiono początkową stronę
  orientacyjną stronami dotyczącymi wzorca LLM.

## [2026-12-13] synthesis | Dodano wiedzę o repozytorium

- Zebrano strukturę modułów z `settings.gradle.kts`, przewodników i zasad w
  `AGENTS.md`.
- Dodano syntezę architektury, katalog modułów, testowania, procesu pracy oraz
  granicy Event/Stream.
- Zauważono brak modułów Logger w tabeli mapy projektu i w grupach strony
  głównej dokumentacji; przewodnik Logger i Gradle je zawierają.

## [2026-12-13] maintenance | Skrócono i spolszczono główny AGENTS.md

- Szczegółowe reguły inżynieryjne przeniesiono do
  `knowledge/wiki/concepts/repository-engineering-rules.md`.
- Główny `AGENTS.md` wskazuje obowiązkową lekturę zasad przed zmianami kodu lub
  testów.

## [2026-12-13] architecture | Wydzielono neutralne kontrakty Cache i Logger

- Dodano moduły `cache:common` i `logger:common`; moduły `core` implementują i
  eksportują warstwy kontraktów.
- Zależności Event, Stream i Idempotency wskazują neutralny kontrakt Logger lub
  Cache bez zależności implementacyjnej.
- Kontrakty Search przeniesiono z `core` do `api`; implementacja repozytorium i
  konfiguracja pozostają w `core`, które eksportuje API.
- Usunięto produkcyjne zależności `api -> core`; konfiguracje Event/Stream i
  SecurityContext należą teraz do modułów `core`.
- Kontrakty Event (routing SPI) przeniesiono do `event:api`; `stream:core` ma
  własny publisher Kafka bez zależności od `event:core`.
- Walidator struktury sprawdza kierunek `core -> api/common` i blokuje
  produkcyjne zależności `api -> core`; nie udało się go uruchomić, bo wrapper
  Gradle nie może pobrać dystrybucji w środowisku bez sieci.
- Zaktualizowano przewodniki, mapę modułów i zasady Logger.
- `:lib:verifyLibraryStructure` nie uruchomił się: wrapper Gradle wymaga
  pobrania Gradle 8.13, a środowisko nie ma dostępu do `services.gradle.org`.

## [2026-12-13] zmiana | Stream używa Redis Pub/Sub do refreshy SSE

Zastąpiono transport refreshy Stream z Kafka na Redis Pub/Sub. Zaktualizowano
kontrakt publikacji, adapter, profile testowe i dokumentację Stream. Szczegóły:
[granica Stream, Redis i SSE](concepts/stream-event-boundary.md).

## [2026-12-15] testy | Standardowe profile dla outboxa

Testy commit i rollback aktywują profile aplikacji oraz profile testowe Kafka
i PostgreSQL. Usunięto wspólny plik pomocniczy publisherów. Profile uruchamiają
broker i bazę we wspólnej sieci, aplikacja testowa uruchamia Connect, a outbox
rejestruje connector.

## [2026-12-13] zmiana | Pub/Sub wydzielony do osobnej rodziny bibliotek

Dodano pubsub:common, pubsub:api i pubsub:core; Stream używa publicznego
kontraktu zamiast bezpośrednio korzystać z Redis. Dodano przewodnik Pub/Sub.

## [2026-12-13] refaktor | Uproszczono modele Search i kontrakty Event

Model zapytań Search i neutralne typy stronicowania są teraz w Kotlinowym
`search:common`; adapter Elasticsearch pozostał w `search:core`. Kontrakty
routingu Event przeniesiono do `event:common`, a wykrywanie typu zdarzenia jest
jawne w kontrakcie i realizowane przez bazowe adaptery w core. Gradle nie był
dostępny do weryfikacji: wrapper nie mógł uzyskać dostępu do blokady dystrybucji
Gradle 8.13 w katalogu użytkownika.

## [2026-12-13] refaktor | Uproszczono obsługę SSE w Stream

Zastąpiono indeks, stan kolejki per subskrypcja i dodatkowe mechanizmy heartbeat
jedną mapą lokalnych subskrypcji oraz prostym wysyłaniem do dopasowanych
emiterów. Zostawiono limity ID i liczby połączeń oraz broadcast Redis Pub/Sub
po commicie. Usunięto metryki, limity per klient, retry publikacji i kod
heartbeat. Walidacja subskrypcji jest w domenie Kotlin; adapter Pub/Sub
obsługuje wspólny kanał w obu kierunkach, model refreshu jest Kotlinowy, a DTO
SSE jest zagnieżdżone w registry. Adaptery i konfigurację umieszczono w
pakietach tematycznych `pubsub`, `sse` i `config`, bez dodatkowego katalogu
`infrastructure`.

## [2026-12-13] refaktor | Usunięto pustą warstwę aplikacyjną Stream

Usunięto `ClientStreamService`, który jedynie przekazywał wywołania. Kontroler
i adapter Pub/Sub delegują bezpośrednio do registry; nie ma już katalogu
`application` bez logiki orkiestracji. Spłaszczono też `infrastructure` do
pakietów `config`, `pubsub` i `sse`.

## [2026-12-13] refaktor | Uproszczono nazwy w Stream

Usunięto prefiks `Client` z typów Stream, m.in. `RefreshNotifier`,
`RefreshMessage`, `StreamRegistry` i `StreamController`. Zaktualizowano
konfigurację, testy i dokumentację.

## [2026-12-13] refaktor | Uproszczono współbieżność StreamRegistry

Zastąpiono globalny monitor `ConcurrentHashMap` i `Semaphore`, który atomowo
pilnuje limitu połączeń. Routing wysyła dopasowane powiadomienia bez tworzenia
tymczasowej listy emiterów; wysyłka korzysta z synchronizacji Springa.

## [2026-12-14] testy | Ujednolicono testy HTTP Idempotency i Security

Testy HTTP Idempotency i Security korzystają teraz z RestAssured wobec uruchomionych aplikacji. Usunięto testowe klienty Feign/Eureka z tych scenariuszy API; testy strumienia SSE i właściwe testy Feign zachowują swoje transporty.

## [2026-12-14] weryfikacja | Uruchomiono pełny zestaw testów bibliotek

gradle test zakończył się pomyślnie: 132 testy w 32 raportowanych zestawach, bez błędów i niepowodzeń. :lib:verifyLibraryStructure potwierdził 37 modułów i 7 rodzin api/common/core. Pełna kompilacja ujawniła brak zależności testowej Search API i OpenFeign w testach Eureki, brak zależności produkcyjnej OpenFeign w Security Core, błąd składni w teście Data, utracony format sufiksów tematów Event oraz brakujące pola w scalonym teście SSE; zostały poprawione.
## [2026-12-14] architektura | Dodano PostgreSQL outbox dla Event

Dodano rodzinę `lib:outbox:common/api/core`; jej publisherzy API są umieszczeni
w `lib:event:api` i rejestrowani przez `EventPublisher`. Commitowe zdarzenia zapisują się w transakcji biznesowej,
rollbackowe mają trwałe próby i recovery. Wysyłkę przejął Debezium Outbox Event
Router zamiast własnego pollera Kafka. Stare bezpośrednie publishery pozostają
w `event:core` jako deprecated. `lib:outbox:api` dostarcza konfigurację, a
`core` writer PostgreSQL i recovery. Kompilacja `event:api`, obu modułów outbox
oraz `:lib:verifyLibraryStructure --rerun-tasks` zakończyła się powodzeniem.

## [2026-12-14] architektura | Rozdzielono publiczne i abstrakcyjne klasy Event

Abstrakcyjne bazy publisherów, w tym outbox, są w `event:core`; klasy `Default...`
używane przez aplikacje oraz domyślne listenery są w `event:api`. Testy integracyjne
pozostają w API, a testy registry w core są jednostkowe. Kompilacja źródeł i testów
API, testów core oraz `:lib:verifyLibraryStructure` zakończyła się powodzeniem.

## [2026-12-14] refaktor | Zastąpiono SQL outboxa encjami JPA

Outbox korzysta teraz z encji `OutboxEventEntity` i `OutboxAttemptEntity` oraz
repozytoriów opartych o `lib:data`. Usunięto ręczną migrację i zapis przez
`JdbcTemplate`; blokowanie prób i ich recovery używa transakcji JPA. Dokumentacja
opisuje wymagane skanowanie encji i zarządzanie schematem JPA.

## [2026-12-14] funkcja | Konfigurowalne tabele outboxa

Dodano ustawienia schematu oraz nazw tabel zdarzeń i prób. Hibernate mapuje je
przez fizyczną strategię nazewnictwa ograniczoną do encji outboxa. Udokumentowano,
że blokady prób są blokadami wierszy PostgreSQL współdzielonymi między procesami;
zwykły odczyt i Debezium ich nie zakładają.

## [2026-12-14] testy | Zweryfikowano transakcje Event i outbox

7 testów bezpośredniej ścieżki Kafka oraz 12 testów publisherów outboxa w Event API
przeszło na Testcontainers. Outbox sprawdzono na PostgreSQL pod kątem commitów,
rollbacku batcha, osieroconej próby po awarii procesu, recovery bez duplikatów,
blokady współdzielonej w PostgreSQL, braku wysyłki bez publishera i zachowania
prób do audytu. Test nie uruchamia Kafka Connect; weryfikuje zapis w schemacie
Debezium Outbox Event Router. `:lib:verifyLibraryStructure` również przeszedł.

## [2026-12-17] poprawka | Stabilizacja diagramów Mermaid

Przypięto Mermaid 11.4.1 i dodano ładowanie przejść D3. Build kontenerowy oraz
test renderowania diagramów Event i Stream w Chrome zakończyły się powodzeniem.
Pages uruchamia test przeglądarkowy przed publikacją.

## [2026-12-17] poprawka | Prefiks serwera testowego Pages

Serwer testowy otrzymuje prefiks użyty podczas budowania. Build z `/jcube/`
oraz test czterech diagramów w Chrome przeszły lokalnie.

## [2026-12-17] konfiguracja | Publikacja wydań w Maven Central

Dodano podpisywanie i publikację bibliotek oraz BOM z `master` po scaleniu
wydania `release/*`. Konfiguracja wymaga sekretów Central Portal i GPG w GitHub
Actions. Zaktualizowano przewodnik instalacji i opis procesu wydawania.

## [2026-12-18] poprawka | Składnia i czytelność workflow wydania

Poprawiono wcięcie nagłówka `release.yml`, które powodowało błąd parsowania YAML.
Długie polecenia rozpoznawania, publikacji i promocji wydania przeniesiono do
skryptów. Testy skryptów wydania przeszły lokalnie.

## [2026-12-18] poprawka | Wznowienie publikacji po scaleniu

Dodano ręczne uruchomienie `tag.yml` na `master` dla istniejącego, scalonego
tagu oraz test nagłówków workflow i rozpoznawania tagów. Osiem testów przeszło.

## [2026-12-18] uproszczenie | Jeden workflow wydania

Po scaleniu `release/*` do `master` jeden workflow tworzy tag, publikuje
GitHub Release i GitHub Packages, a następnie Maven Central. Usunięto osobny
workflow tagowania i promocję prerelease. Zachowano ręczne wznowienie z tagu.

## [2026-12-18] konfiguracja | Pages w workflow wydania

Przeniesiono budowanie, test Mermaid i publikację GitHub Pages do `release.yml`.
Dokumentacja jest publikowana przy każdym pushu do `master`.

## [2026-12-18] wydajność | Równoległy Gradle i wspólna kompilacja wydania

Włączono dwa workery i cache builda w CI oraz wydaniu. Publikacje GitHub
i Central wykorzystują ten sam checkout. Docusaurus korzysta z cache npm.

## [2026-12-18] konfiguracja | Limity workerów CI i wydania

Ustawiono 4 workery dla testów CI i zgodności Spring oraz 8 dla publikacji
GitHub Packages i Maven Central.

## [2026-12-18] konfiguracja | Tagi na gałęziach wydania

Tag i GitHub Release powstają po pushu na `release/*`. Publikację Maven Central
uruchamia ręcznie operator, podając istniejący tag.

## [2026-12-18] wydanie | Ponowne użycie artefaktów Maven

Wydanie zapisuje repozytorium Maven jako artefakt Actions. Ręczna publikacja
sprawdza commit przebiegu, podpisuje gotowe pliki i wysyła je do Central Portal.

## [2026-12-18] testy | Równoległe klasy JUnit

Włączono równoległe klasy z limitem dwóch wątków. Współdzielone dane testów
otrzymały blokady, a test HTTP idempotencji korzysta z losowego portu.

## [2026-12-23] zależności | Redis i Kafka jako zależności aplikacji

Adaptery Cache i Pub/Sub oraz Event kompilują się z opcjonalnymi zależnościami
Spring przez compileOnly. [Cache](../../docs/libraries/cache.md) i
[Event](../../docs/libraries/event.md) opisują konfigurację aplikacji.

## [2026-12-23] zależności | Jawne moduły core w aplikacji

Moduły API kompilują się z własnym core przez `compileOnly`, a core z własnym
common przez `compileOnly`. Aplikacje deklarują używane implementacje jawnie.
Zaktualizowano przewodniki instalacji i kontrolę struktury Gradle.

## [2026-12-23] zależności | Kontrakty między rodzinami

Obce API są zależnościami compileOnly modułów api i core. Kontrakt
EntityViewExecutor przeniesiono do Data API, a konfigurację Blaze do Data core,
z zachowaniem nazw klas. Outbox importuje konfigurację Data przez selektor Spring.

## [2026-12-23] licencja | PolyForm Noncommercial

Nowe wydania JCube korzystają z PolyForm Noncommercial 1.0.0. Zmieniono LICENSE,
README i metadane Maven. JAR-y zawierają licencję w META-INF. Wcześniejsze
wydania MIT zachowują swoje warunki.

## [2026-12-23] wydania | Ręczne publikacje i tag po scaleniu

Tag powstaje po scaleniu PR z gałęzi release do master i zwiększa PATCH.
Dokumentacja, GitHub Packages i Maven Central mają osobne ręczne workflow.
Central korzysta z artefaktu przygotowanego przez GitHub Packages.

## [2026-12-23] zależności | Zależności przechodnie bibliotek

Moduły API pobierają implementacje core, a zależności produkcyjne bibliotek
są publikowane przechodnio. Data i Event eksportują core przez `api` ze względu
na publiczne typy. Kontrakt EntityViewExecutor znajduje się w Data core pod
dotychczasową nazwą pakietu. Zaktualizowano przewodniki instalacji i kontrolę
struktury modułów.

## [2026-12-23] wydania | GitHub Release po scaleniu

Workflow tworzący tag wydania tworzy również GitHub Release z tym tagiem
i wygenerowanymi informacjami o zmianach. Ponowienie pomija istniejące wydanie.

## [2026-12-23] wydania | Pre-release dla pozostałych gałęzi

Scalenie `release/*` do `master` tworzy Latest, a do pozostałych gałęzi
GitHub Pre-release. Oba używają numerowanych tagów wydania.

## [2026-12-23] publikacja | Kontrakty common w artefaktach API

Źródła modułów `lib:*:common` są kompilowane w API. Moduły te pominięto
w publikacji i BOM. EventOutboxWriter należy do źródeł Event common.
Moduł `test:common` pozostaje publikowany jako infrastruktura testowa.

## [2026-12-23] dokumentacja | Odznaka Maven

Dodano do [README](../../README.md) odznakę Maven prowadzącą do BOM
w Maven Repository.

## [2026-12-23] dokumentacja | Odznaka publikacji Maven Central

README pokazuje stan workflow publikacji Maven Central.

## [2026-12-23] dokumentacja | Domena GitHub Pages

Workflow wdraża dokumentację w środowisku `github-pages` pod adresem
[jcube.ravcube.com](https://jcube.ravcube.com). Zachowano branch `documentation`.
Konfiguracja domeny w ustawieniach Pages i DNS jest wymagana w GitHub.

## [2026-12-23] dokumentacja | Pierwsze kroki jako strona startowa

[Instalacja i pierwsze użycie](../../docs/index.md) otwierają dokumentację. Usunięto stronę pośrednią i zaktualizowano odnośniki oraz menu.

## [2026-12-23] dokumentacja | Pakiety bibliotek w pierwszych krokach

[Strona startowa](../../docs/index.md) zawiera tabelę współrzędnych Maven i Gradle wszystkich bibliotek z odnośnikami do przewodników.

## [2026-12-24] refaktoryzacja | Jedna biblioteka na projekt Gradle

Scalono źródła i testy dawnych modułów api, core i common. Biblioteki publikują artefakty com.ravcube.jcube:<nazwa>. Zaktualizowano BOM, weryfikację publikacji i [zasady granic](concepts/module-boundaries.md). Implementacje ukryto w pakietach Java tam, gdzie pozwalają na to zależności.

## [2026-12-24] refaktoryzacja | Hermetyzacja implementacji

Połączono sześć klas pomocniczych z właścicielami w postaci prywatnych klas zagnieżdżonych. Zachowano osobne klasy wymagane przez konfigurację Spring i publiczne kontrakty. Zaktualizowano testy widoczności i [zasady granic](concepts/module-boundaries.md).

## [2026-12-24] refaktoryzacja | Hermetyzacja Event

Połączono implementacje routingu i listenerów Kafka z konfiguracjami Spring.
Usunięto osobne rejestry routingu, a testy zachowania skierowano na publiczne
kontrakty. Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Publikacja transakcyjna Event

Połączono wewnętrzne klasy publikacji Spring w TransactionPublisher. Zachowano
pakiety publicznych klas rozszerzeń. Testy Spring i kompilacja klienta spoza
pakietu potwierdziły dostępność dotychczasowych metod.

## [2026-12-24] refaktoryzacja | Event z adnotacją

Zastąpiono rodziny klas bazowych jednym EventListener i adnotacją Event.
Fabryka wybiera transport DEFAULT, KAFKA lub OUTBOX. Zachowano trwałe próby
rollbacku w Outbox. Zaktualizowano [opis Event](concepts/event-reference.md)
i [Outbox](concepts/event-outbox.md).

## [2026-12-24] refaktoryzacja | Konfiguracja Event w Kotlinie

Przeniesiono routing, fabrykę transportów i konsumenta Kafka do prywatnych klas zagnieżdżonych w EventConfiguration.kt. Zachowano publiczne kontrakty Java. Testy Event, publikacji transakcyjnej i widoczności Outbox przeszły. Zaktualizowano odnośniki w [opisie Event](concepts/event-reference.md) i [Outbox](concepts/event-outbox.md).

## [2026-12-24] refaktoryzacja | Podział konfiguracji Event

Przywrócono konfigurację Spring i obsługę cyklu życia Kafka w Javie. Routing i fabryka transportów pozostają w Kotlinie. Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] styl | Jawne typy w Event

Usunięto `var` z konfiguracji i testów Event. Zapisano preferencję w [zasadach rozwoju](concepts/repository-engineering-rules.md).

## [2026-12-24] refaktoryzacja | Zachowanie enumów Event

Przeniesiono wybór transportu do EventType oraz mapowanie fazy i statusu transakcji do EventPhase. Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Uproszczenie Kotlin Event

Połączono obsługę Kafka z fabryką transportów i przeniesiono odczyt adnotacji do routingu. Testy Event potwierdziły zachowanie publikacji i odbioru.

## [2026-12-24] refaktoryzacja | Model Event w Kotlinie

Przeniesiono definicję zdarzenia, typ i fazę do Kotlinu. Routing Spring,
transakcje i transporty działają w Javie. Zaktualizowano
[opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Kontrakty Event w Javie

Przywrócono publiczne enumy, interfejsy i adnotację w Javie. Wewnętrzna
definicja zdarzenia pozostaje w Kotlinie.

## [2026-12-24] refaktoryzacja | Trasy Event i źródła

Przeniesiono EventRuntime do EventConfiguration. Kotlin sprawdza definicje,
konflikty tematów i typ odebranego zdarzenia. EventSource udostępnia fazę
i rozpoznaje źródła Kafka, z czego korzysta zapis Outbox.
Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Fazy transakcji Event

EventPhase dopasowuje status zakończenia transakcji. Konfiguracja rejestruje
synchronizację Spring i uruchamia akcję dla pasującej fazy.

## [2026-12-24] refaktoryzacja | Wybór publikacji Event

EventType wybiera operację publikacji. EventFactory wykonuje operacje Spring,
Kafka i Outbox. Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Inicjalizacja routingu Event

Routing korzysta z SingletonSupplier Springa. Synchronizacja startu i zatrzymania
konsumenta Kafka chroni zmianę stanu cyklu życia.

## [2026-12-24] refaktoryzacja | Rejestracja listenerów Event

Wydzielono rozpoznawanie typu listenera do metody resolveEventType.
Tworzenie routingu zachowuje kolejność listenerów i walidację tematów.

## [2026-12-24] refaktoryzacja | Publikacja Kafka Event

Rozdzielono budowanie rekordu Kafka, wybór loggera i wysyłkę w EventConfiguration.
Testy Event potwierdziły zachowanie publikacji.

## [2026-12-24] refaktoryzacja | Cykl życia KafkaConsumer

KafkaConsumer deleguje start, stop i stan do kontenera Spring Kafka.
Bez zarejestrowanych tematów zgłasza stan zatrzymany.

## [2026-12-24] refaktoryzacja | Konfiguracja Event

EventRoutes przechowuje i wywołuje listenery. EventConfiguration rozpoznaje
typy listenerów w Springu i deleguje routing. Usunięto pomocniczy rekord Routing.
Zaktualizowano [opis Event](concepts/event-reference.md).

## [2026-12-24] refaktoryzacja | Outbox w Event

Przeniesiono implementację i test widoczności Outbox do projektu Event.
Usunięto projekt i artefakt outbox z BOM. Zaktualizowano przewodniki,
[katalog modułów](concepts/module-catalog.md) i [opis Outbox](concepts/event-outbox.md).
Publikacja JAR i kompilacja klienta przeszły. Testy integracyjne wymagają
działającego środowiska Docker lub Podman.

## [2026-12-24] refaktoryzacja | Konfiguracja i recovery Outbox

Połączono konfiguracje Outbox i bezpośrednio zaimportowano BlazeConfig.
Usunięto podwójne przetwarzanie zaufanych pakietów. Zapis rollbacku i recovery
korzystają z danych zapisanej próby. Testy Event i publikacja klienta przeszły.
Pełna weryfikacja transakcji Outbox wymaga środowiska kontenerowego.

## [2026-12-24] refaktoryzacja | Model domenowy Outbox

Wydzielono niezmienny model wiadomości i walidację zaufanych pakietów do Kotlinu.
Encja próby pilnuje przejścia do COMMITTED. Testy jednostkowe Event i kontrola
struktury bibliotek przeszły. Testy transakcyjne wymagają środowiska kontenerowego.

## [2026-12-24] refaktoryzacja | Adaptery w konfiguracji Outbox

Przeniesiono zapis, recovery, rejestrację Debezium i integrację JPA do klas
zagnieżdżonych w EventOutboxConfiguration. Modele Kotlin, encje i repozytoria
pozostały osobno. Testy Event i kontrola struktury bibliotek przeszły.

## [2026-12-24] refaktoryzacja | Harmonogram i ustawienia Outbox

Harmonogram recovery działa w writerze. Nazwy tabel mają wspólne źródło
konfiguracji, a budowanie ustawień Debezium i blokowanie prób wydzielono do metod.

## [2026-12-24] refaktoryzacja | Fabryka wiadomości Outbox

Model Kotlin wyznacza temat, klucz i typ zdarzenia. Adapter Java wykonuje
serializację JSON i przekazuje wynik do fabryki.

## [2026-12-24] refaktoryzacja | Przejścia prób Outbox

Wspólna reguła w enumie Status chroni wszystkie stany końcowe przed zmianą.
Encja deleguje zakończenie próby do enuma.

## [2026-12-24] refaktoryzacja | Helper przejść Outbox

Regułę zakończenia próby przeniesiono do Kotlinowego `OutboxAttemptTransitions`.
Enum statusu i encja JPA pozostają w Javie.

## [2026-12-24] refaktoryzacja | Spłaszczenie pakietu Outbox

Encje, repozytoria i regułę przejść przeniesiono do wspólnego pakietu
`com.ravcube.jcube.lib.event.outbox`. Encje i repozytoria mają widoczność pakietową.

## [2026-12-24] refaktoryzacja | Podział konfiguracji Outbox

Writer, rejestracja Debezium i integracja JPA działają w osobnych klasach
pakietowych. Ustawienia tabel i Kafka Connect walidują własne rekordy.

## [2026-12-24] refaktoryzacja | Pakiety Event i Outbox

Przeniesiono implementację Outbox do `com.ravcube.jcube.lib.outbox` w module
`lib:event`. Dokumentacja pokazuje Event i Outbox równolegle.

## [2026-03-19] refaktoryzacja | Przejścia stanu encji Outbox

Regułę zakończenia próby umieszczono w prywatnej metodzie `OutboxAttemptEntity`.
Usunięto osobny plik `OutboxAttemptTransitions.kt`. Testy wybranych klas Event
i weryfikacja struktury biblioteki przeszły. Pełny `check` zatrzymał się na testach
Cache z brakującą klasą `DefaultCacheStore` i niedostępnym Dockerem.

## [2026-03-19] refaktoryzacja | Lombok w encji próby Outbox

Gettery i chroniony konstruktor bezargumentowy `OutboxAttemptEntity` generuje
Lombok. Zachowano widoczność metod i reguły przejść. Wybrane testy Event,
struktura biblioteki i metadane przeszły. Pełny `check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Rejestrator Kafka Connect

W `OutboxConnectorRegistrar` wydzielono obsługę próby rejestracji i uproszczono
sprawdzanie odpowiedzi HTTP. Zachowano rejestrację w tle i ponawianie prób.
Lombok generuje też dostęp do identyfikatora `OutboxEventEntity` i jej chroniony
konstruktor bezargumentowy. Wybrane testy Event i weryfikacja struktury przeszły.
Pełny `check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Konfiguracja JPA Outbox

Strategia nazw korzysta bezpośrednio z `OutboxTables` i mapuje nazwy tabel przez
`switch`. Test mapowania przeszedł na Boot 3.5.6 i 4.2.0. Pełny `check` zatrzymał
się na testach Cache.

## [2026-03-19] refaktoryzacja | Płaski pakiet EventPublisher

Przeniesiono `EventPublisher` do `com.ravcube.jcube.lib.event` i zaktualizowano
importy w kodzie, testach, dokumentacji i przykładach konsumenta. Wybrane testy
Event i weryfikacja struktury przeszły. Pełny `check` zatrzymał się na testach
Cache. Budowa dokumentacji wymaga niedostępnego runtime Docker lub Podman.

## [2026-03-19] refaktoryzacja | Płaski pakiet Stream

Klasy produkcyjne Stream przeniesiono do `com.ravcube.jcube.lib.stream`.
Zaktualizowano importy, testy widoczności i dokumentację. Testy jednostkowe oraz
weryfikacja struktury przeszły. Testy integracyjne wymagają działającego Dockera
lub Podmana z Redis. Pełny `check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Uproszczenie StreamRegistry

Usunięto powielający wiadomość model `Refresh`. Uproszczono zarządzanie
wykonawcą i sprzątanie po błędzie inicjalizacji SSE. Testy jednostkowe Stream
przeszły. Pełny `check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Nazwy Stream

Skrócono nazwy konfiguracji, wiadomości, adaptera i wyjątku limitu.
Zaktualizowano importy, testy i dokumentację. Testy jednostkowe Stream oraz
weryfikacja struktury przeszły. Pełny `check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Struktura testów Stream

Testy i ich pomocnicze klasy umieszczono w pakiecie Stream. Skrócono nazwy
testów integracyjnych i aplikacji testowej. Testy jednostkowe przeszły.
Integracyjne wymagają działającego runtime kontenerowego, a pełny `check`
zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Pub/Sub w module Stream

Przeniesiono kontrakty i adapter Redis do pakietu `com.ravcube.jcube.lib.pubsub`
w artefakcie Stream. Usunięto osobny projekt Gradle Pub/Sub i jego zależności
u konsumentów. Sprawdzono JAR, POM, BOM i testy jednostkowe Stream. Pełny
`check` zatrzymał się na testach Cache.

## [2026-03-19] refaktoryzacja | Uproszczenie Pub/Sub

Kontrakty mają nazwy `Publisher` i `MessageHandler`, a implementacja Redis
nosi nazwę `RedisPublisher`. Konfiguracja rejestruje listener bez dodatkowej
klasy konfiguracyjnej. Testy jednostkowe Stream i struktura bibliotek przeszły.
Pełny `check` zatrzymał się na testach Cache.
## [2026-03-19] refaktoryzacja | Security bez Keycloak

Usunięto klienta Feign, endpointy logowania i konfigurację Keycloak
z biblioteki Security. Pozostawiono JWT Spring Security i kontekst żądania.
Testy Security i weryfikacja publikacji przeszły.

## [2026-03-19] refaktoryzacja | Security, Idempotency i odporność

Połączono Idempotency i Fault Tolerance z artefaktem Security. Kod idempotencji znajduje się w pakiecie `idempotency`, a ustawienia
odporności w profilu Spring. Zachowano
profil `fault-tolerance` i ustawienia idempotencji.

## [2026-03-19] refaktoryzacja | Przestrzeń nazw bibliotek

Usunięto segment `.lib` z pakietów bibliotek. Zaktualizowano importy,
metadane Spring, konfigurację testową Kafka i przewodniki. Współrzędne
Maven pozostają bez zmian.

## [2026-03-19] build | Publikacja tylko bibliotek produkcyjnych

Wyłączono publikację modułów testowych i usunięto je z BOM. Pozostają
dostępne jako zależności projektowe w testach repozytorium.

## [2026-03-19] refaktoryzacja | Nazwy Search

Uproszczono nazwy konfiguracji, repozytorium i modeli zapytań Search.
Zaktualizowano importy, testy i dokumentację.

## [2026-03-19] testy | Izolacja tematów Event i Outbox

Rozdzielono tematy testowe Kafka i Outbox. Test odrzucenia zdarzenia bez
`@Event` sprawdza wyjątek i brak wpisu Outbox. Testy integracyjne wymagają
działającego Dockera.

## [2026-03-19] testy | Czytelność testów Outbox

Uproszczono testy publikacji commit i rollback, wydzielono sprawdzanie
wiadomości i konfigurację integracji. Recovery i blokady sprawdza osobna klasa
w pakiecie Outbox. Pełny zestaw Event przeszedł 56 testów.

## [2026-03-19] ci | Tagowanie po scaleniu do release

Workflow uwzględnia gałąź docelową release, zachowując obsługę PR z release.
Dodano test warunku i wyboru nazwy gałęzi wydania.

## [2026-11-03] data | Kontrakt audytu encji

Dodano `BaseEntity<ID>` rozszerzający `EntityClass<ID>` o daty i autorów
utworzenia oraz aktualizacji. Uzupełniono opis Data i przewodnik biblioteki.
Test kontraktu oraz generowanie POM i metadanych zakończyły się pomyślnie.

## [2026-11-03] data | Klasa bazowa JPA

Zmieniono `BaseEntity` na klasę abstrakcyjną z polami i callbackami
`@PrePersist` oraz `@PreUpdate`. Daty ustawia cykl życia JPA.

## [2026-11-03] data | Czas przy każdym zapisie

Repozytorium Data odświeża `updatedAt` przy `save` również dla encji bez innych
zmian. Dodano test integracyjny zapisu encji zarządzanej i odłączonej.

## [2026-11-03] refaktoryzacja | Lombok w BaseEntity

Gettery i settery klasy `BaseEntity` generuje Lombok podczas kompilacji.
Testy klasy bazowej i generowanie metadanych zakończyły się pomyślnie.

## [2026-11-03] data | Ochrona pól audytu

Usunięto publiczne settery pól audytu `BaseEntity`. Czas aktualizacji jest
ustawiany wewnętrznie przez `markUpdated()` i callbacki JPA.

## [2026-11-03] data | BaseEntity bez identyfikatora

Usunięto identyfikator i parametr typu z `BaseEntity`. Lombok generuje gettery
pól audytowych. Identyfikator może być mapowany w encji potomnej.

## [2026-11-03] data | Globalny dostawca autora

Włączono audyt Spring Data JPA w `BlazeConfig`. Bean `AuditorAware<String>`
dostarcza autora dla `createdBy` i `updatedBy` bez zależności od Security.
Test audytu z H2 potwierdza ustawianie autora przy tworzeniu i aktualizacji.

## [2026-11-03] data | Wersjonowanie i miękkie usuwanie

Dodano klasy `VersionedEntity`, `SoftDeleteEntity` i `SoftVersionedEntity`.
Repozytoria Data oznaczają rekordy przy `delete`, a Hibernate filtruje je po
`softDeleted`. Testy H2 sprawdzają blokadę optymistyczną i historię Envers.

## [2026-11-03] data | Ochrona przed fizycznym usunięciem

Callback `@PreRemove` blokuje bezpośrednie usuwanie encji soft delete przez JPA.
Repozytoria Data nadal wykonują miękkie usuwanie.

## [2026-11-03] data | Natywne usuwanie Hibernate

Zastąpiono obsługę usuwania w repozytorium przez `@SoftDelete` Hibernate.
Test H2 potwierdza miękkie usunięcie przez bezpośrednie `EntityManager.remove`.
Envers rejestruje usunięcie jako `DEL` dla encji oznaczonych `@Audited`.

## [2026-11-03] data | Wersja przy miękkim usunięciu

Integracja Hibernate zwiększa wersję `SoftVersionedEntity` przed usunięciem.
Test H2 potwierdza wzrost wersji i odrzucenie usunięcia nieaktualnej encji.
Sama zmiana pola w `@PreRemove` nie zwiększała wersji w bazie.

## [2026-11-03] data | Metadane miękkiego usunięcia

Integrator zapisuje `deletedAt` i `deletedBy` przed usunięciem. Autora pobiera
z `AuditorAware<String>`. Repozytoria Data wykonują usuwanie soft delete
pojedynczo również dla metod batch, aby zachować metadane.

## [2026-11-03] testy | Niezależny test Envers

Test historii Envers korzysta z osobnej encji `EnversTestItem` oznaczonej
`@Audited`, bez dziedziczenia po `BaseEntity`. Testy hierarchii sprawdzają
wersjonowanie i miękkie usuwanie.

## [2026-11-03] data | Identyfikator przez konstruktor

Usunięto `setId` z `EntityClass` i implementacji Outbox. Encje testowe z
identyfikatorami nadawanymi przez aplikację przyjmują je w konstruktorze.

## [2026-11-03] data | Testy PostgreSQL i Blaze

Testy Data korzystają z PostgreSQL Testcontainers. Sprawdzają projekcje Blaze,
wersjonowanie, soft delete i rewizje Envers dla audytowanych encji. Usunięto
testy refleksji i callbacków oraz zależność H2 z modułu Data. Weryfikacja
`:lib:data:test` zakończyła się pomyślnie na Podmanie.

## [2026-11-03] data | Czytelne scenariusze encji

Test hierarchii rozdzielono według wersjonowania, soft delete i ich połączenia.
Metadane usunięcia są odczytywane jako nazwane rekordy w testach PostgreSQL.

## [2026-11-03] data | Repozytorium historii Envers

`AuditedGenericRepository` łączy `GenericRepository` z `RevisionRepository`.
Fabryka Data dołącza implementację Spring Data Envers. Testy PostgreSQL
sprawdzają odczyt rewizji, ich typy i stronicowanie dla wersjonowanych encji
oraz encji z soft delete.

## [2026-11-03] data | Serwis historii Envers

`AuditedGenericService` rozszerza `GenericService` o odczyt rewizji przez
`AuditedGenericRepository`, w tym odczyt stronicowany.

## [2026-11-03] data | Przywracanie pól z rewizji

`AuditedGenericService.restore` kopiuje podstawowe audytowane pola na istniejącą
encję. Pomija wersję, identyfikator, metadane i relacje. Testy PostgreSQL
potwierdzają nową rewizję i zachowanie pola `@NotAudited`.

## [2026-11-03] data | Cofnięcie ostatniej zmiany

`AuditedGenericService.restoreLast` przywraca przedostatnią rewizję jako nową
zmianę. Brak poprzedniej rewizji zgłasza `EntityNotFoundException`.

## [2026-11-03] testy | Jawne typy Java

Deklaracje `var` w testach Java zastąpiono jawnymi typami. Kompilacja testów
modułów Cache, Data i Security zakończyła się pomyślnie.

## [2026-11-03] data | Uproszczenie testu Envers

Test historii korzysta z `AuditedGenericService`. Usunięto bezpośrednie
zapytanie `AuditReader` z testów Data.

## [2026-12-29] data | Autokonfiguracja i generowanie QueryDSL

Data skanuje domyślne pakiety Spring Boot i rejestruje repozytoria z fabryką Blaze oraz widoki. Test konsumenta sprawdza repozytorium i widok poza pakietem JCube. Przewodnik opisuje procesor QueryDSL w projekcie aplikacji.

Rejestracja Outbox dodaje swój pakiet do skanowania Spring Boot. Testy Data, Event i pełne check przeszły. Dokumentację zbudowano lokalnie przez npm.

## [2026-12-29] data | Zakres zależności publicznych

Data udostępnia przez api typy JPA, Hibernate integratora, QueryDSL Core i Blaze używane w publicznych sygnaturach. Pozostałe zależności są wewnętrzne. Kompilacja przykładowego konsumenta wariantu java-api przeszła.

## [2026-12-29] data | Envers w publicznym API

Data udostępnia Hibernate Envers przez api. Jakarta Persistence udostępnia adnotacje relacji i CascadeType.

## [2026-12-29] data | Zależności infrastruktury w aplikacji

Decyzja o eksporcie Envers została zastąpiona konfiguracją compileOnly dla całego stosu Data. Przewodnik Data opisuje zależności aplikacji, procesor QueryDSL i adnotacje relacji. Outbox wymaga tego samego stosu.

## [2026-12-29] biblioteki | Zależności deklarowane przez aplikację

Wszystkie osiem bibliotek publikuje JAR bez zależności przechodnich. Zależności
infrastruktury i między bibliotekami są deklarowane jako `compileOnly`, a przewodniki
opisują wymagane artefakty aplikacji. Autokonfiguracja Security pomija integracje
idempotencji, gdy brakuje ich klas. Pełne testy Gradle i kontrola POM oraz metadanych
przeszły. Docusaurus zbudował się lokalnie, ponieważ zdalny Podman nie obsługuje
eksportu używanego przez `doc-build`.

## [2026-12-29] dokumentacja | Przewodniki wdrożeniowe modułów

Menu publiczne zawiera Jak zacząć oraz osiem bibliotek na tym samym poziomie.
Strony modułów opisują zależności, konfigurację Spring i YAML. Szczegóły użycia
znajdują się na stronach podrzędnych. Usunięto publiczne strony modułów testowych.

## [2026-12-29] dokumentacja | Wspólna konfiguracja Stream i Pub/Sub

Konfiguracja Redis i profili Stream oraz Pub/Sub znajduje się w
[jednym przewodniku](../../docs/libraries/stream/configuration.md).
Pozostałe strony odsyłają do wspólnego przykładu YAML.

## [2026-12-29] biblioteki | Autokonfiguracja Spring Boot

Dodano rejestrację konfiguracji Cache, Logger, Search, Security, Event, Outbox,
Stream i Pub/Sub przez mechanizm Spring Boot. Przewodniki opisują warunki
aktywacji bez ręcznego `@Import`.

## [2026-12-29] biblioteki | Główna autokonfiguracja Data

DataAutoConfiguration importuje BlazeConfig i przejmuje warunki oraz kolejność autokonfiguracji. Event jest uruchamiany przed Data.

## [2026-12-29] dokumentacja | Diagramy działania bibliotek

Dodano diagramy Mermaid przepływów, cyklu życia i integracji do publicznych przewodników. Składnię sprawdzono w przeglądarce, a dokumentację zbudowano lokalnie.

## [2026-12-29] biblioteki | Zakresy zależności publikowanych

Biblioteki JCube używają implementation dla wymaganych zależności, runtimeOnly dla implementacji wykonawczych oraz compileOnly dla opcjonalnych integracji. Weryfikacja struktury zabrania api i compileOnlyApi w bibliotekach. Opublikowane metadane sprawdzono na niezależnych konsumentach Gradle.

## [2026-12-29] dokumentacja | Encje przykładowe Data

Przykład relacji Purchase i PurchaseLine korzysta z SoftVersionedEntity, EntityClass i Audited.

## [2026-12-29] biblioteki | Usunięcie Eureki

Usunięto bibliotekę Eureka, moduł testowy, przewodniki i zależności konsumentów weryfikacyjnych.

## [2026-12-31] security | Wybór sposobu uwierzytelniania

Dodano opcjonalne lokalne logowanie Spring Security z JWT oraz konfigurację
introspekcji tokenów opaque. Zewnętrzne JWT nadal korzystają z JwtDecoder.
Przewodnik Security opisuje konfigurację i punkty rozszerzeń.

## [2027-01-02] dokumentacja | Eksport przez Podman remote

Skrypt Windows kopiuje statyczną stronę z kontenera obrazu docs-build.
Zweryfikowano zadanie doc-build z Podmanem remote.

## [2027-01-02] security | Kontekst żądania Spring

SecurityContext jest beanem RequestScope. Aplikacje wstrzykują go przez konstruktor.
Usunięto statyczny ThreadLocal i ContextFilter.
