# Zegar Światowy – Aplikacja Mobilna z Nawigacją

**Środowisko docelowe:** Android 17 (API 37), Android Studio Quail 4 (2026.1.4)  
**Stos technologiczny:** Kotlin, Jetpack Compose, Material 3, AndroidX Navigation 3, `java.time`, Kotlin Coroutines

---

## 1. Architektura i funkcjonalność aplikacji

Aplikacja realizuje funkcjonalność wielostrefowego zegara światowego opartego na bazie stref czasowych **IANA**. Interfejs użytkownika został zaprojektowany w **Jetpack Compose** z wykorzystaniem komponentów **Material 3** oraz autorskiego motywu kolorystycznego obsługującego tryb jasny i ciemny.

### Struktura ekranów
1. **Ekran konfiguracji stref (`ZoneSelectionScreen`):** Umożliwia wybór dowolnej liczby stref czasowych z predefiniowanej listy identyfikatorów IANA (m.in. *Europe/Warsaw*, *America/New_York*, *Asia/Tokyo*). Stan zaznaczenia jest utrwalany przy zmianach konfiguracji urządzenia przy użyciu `rememberSaveable`.
2. **Ekran prezentacji czasu (`ClocksScreen`):** Wyświetla bieżący czas lokalny urządzenia wraz z datą formatowaną zgodnie z ustawieniami regionalnymi systemu (`Locale.getDefault()`) oraz karty zegarów dla wybranych stref wraz z wyliczoną różnicą godzinową względem czasu lokalnego.

### Prezentacja interfejsu

| Ekran wyboru stref czasowych | Ekran zegarów dla wybranych stref |
| :---: | :---: |
| ![Ekran wyboru stref](screeny/ekran1_wyboru.png) | ![Ekran zegarów](screeny/ekran2_zegary.png) |

| Zachowanie stanu po obrocie ekranu |
| :---: |
| ![Ekran po obrocie](screeny/ekran_obrot.png) |

---

## 2. Kluczowe decyzje implementacyjne

### Obsługa czasu i stref czasowych (`java.time` vs `minSdk`)
Do przetwarzania czasu i stref wykorzystano nowoczesne, niemutowalne API z pakietu `java.time` (`Instant`, `ZonedDateTime`, `ZoneId`, `DateTimeFormatter`), całkowicie rezygnując z przestarzałych klas `Date`, `Calendar` oraz `SimpleDateFormat`.

Pakiet `java.time` jest natywnie dostępny od **Androida 8.0 (API 26)**. W projekcie zdecydowano się na **podniesienie minimalnej wersji SDK (`minSdk = 26`)** zamiast włączania mechanizmu *core library desugaring*.
* **Uzasadnienie:** System Android 8.0 został wydany w 2017 roku, a udział starszych wersji (API 24–25) w 2026 roku jest marginalny (poniżej 1% aktywnych urządzeń). Podniesienie `minSdk` eliminuje konieczność dołączania dodatkowych bibliotek transpilujących (`desugar_jdk_libs`), upraszcza konfigurację kompilacji w Gradle i pozwala na bezpośrednie wykorzystanie natywnej implementacji maszyny wirtualnej ART.

### Identyfikatory IANA a zmienność przesunięć czasowych (DST)
Wszystkie strefy czasowe w aplikacji są identyfikowane za pomocą nazw regionów z bazy **IANA** (np. `Europe/Warsaw`, `America/New_York`), a nie poprzez stałe przesunięcia względem czasu uniwersalnego (np. `GMT+1`).

Stałe przesunięcie nie uwzględnia sezonowych zmian czasu (DST – *Daylight Saving Time*) ani faktu, że różne regiony świata zmieniają czas w innych terminach:
* Przez większość roku różnica czasu między Warszawą a Nowym Jorkiem wynosi **$6\text{ godzin}$** (zimą: `CET` $\text{UTC}+1$ vs `EST` $\text{UTC}-5$; latem: `CEST` $\text{UTC}+2$ vs `EDT` $\text{UTC}-4$).
* Przez około **2–3 tygodnie w marcu** (USA przechodzi na czas letni w drugą niedzielę marca, Europa dopiero w ostatnią niedzielę marca) oraz przez **tydzień na przełomie października i listopada** (Europa wraca na czas zimowy w ostatnią niedzielę października, USA w pierwszą niedzielę listopada) zmiany te nie pokrywają się. W tym okresie przesunięcie między miastami odbiega od standardowych $6\text{ godzin}$ (wynosi $5\text{ godzin}$, a w relacjach ze strefami o odwróconym cyklu pór roku – $7\text{ godzin}$). Identyfikator IANA zawiera pełną bazę reguł historycznych i przyszłych zmian, gwarantując poprawność obliczeń przez cały rok.

### Synchronizacja odświeżania i zarządzanie cyklem życia
Odświeżanie zegarów zrealizowano w korutynie powiązanej z cyklem życia kompozycji (`LaunchedEffect`) z zastosowaniem `repeatOnLifecycle(Lifecycle.State.RESUMED)`:
* **Eliminacja dryfu czasowego:** Zamiast stałego opóźnienia `delay(1000L)`, które kumuluje czas wykonania instrukcji i powoduje stopniowe opóźnianie się zegara, pętla wylicza dokładny czas pozostały do kolejnej pełnej sekundy: `1000L - (System.currentTimeMillis() % 1000L)`.
* **Oszczędność zasobów w tle:** Wykorzystanie stanu `Lifecycle.State.RESUMED` gwarantuje, że pętla odświeżająca działa wyłącznie wtedy, gdy ekran zegarów jest aktywnie wyświetlany użytkownikowi. Przejście aplikacji w tło automatycznie zawiesza korutynę.

---

## 3. Analiza porównawcza modeli nawigacji

W ramach projektu zaimplementowano i przetestowano dwa podejścia do nawigacji między ekranami: klasyczny model wieloaktywnościowy (`MainActivity` $\rightarrow$ `TimeActivity`) oraz nowoczesną architekturę opartą na pojedynczej aktywności i bibliotece **AndroidX Navigation 3** (`SingleActivityMain`).

### Zachowanie stosu aktywności podczas obrotu ekranu
W wariancie dwuekranowym przejście na drugi ekran umieszcza `TimeActivity` na wierzchu systemowego stosu zadań (*Back Stack*), podczas gdy `MainActivity` przechodzi w stan zatrzymany (`onStop`), pozostając w pamięci. 

Obrót urządzenia w trakcie wyświetlania drugiego ekranu powoduje zniszczenie i ponowne utworzenie **wyłącznie jednej aktywności** – tej znajdującej się na wierzchu stosu (`TimeActivity`: `onPause` $\rightarrow$ `onStop` $\rightarrow$ `onDestroy` $\rightarrow$ `onCreate` $\rightarrow$ `onStart` $\rightarrow$ `onResume`). Aktywność `MainActivity` znajdująca się pod spodem nie jest w tym momencie niszczona; system odtworzy ją dopiero w chwili powrotu użytkownika przyciskiem wstecz, aby dopasować jej układ do nowej orientacji ekranu.

### Zestawienie obu architektur

| Kryterium | Model wieloaktywnościowy (`Intent`) | Architektura Single-Activity (`Navigation 3`) |
| :--- | :--- | :--- |
| **Przekazywanie parametrów** | Serializacja listy danych do obiektu `Bundle` wewnątrz `Intent` (`putStringArrayListExtra`) z użyciem klucza tekstowego (`String`) oraz ręczny odczyt z obsługą wartości domyślnej. Brak weryfikacji typów na etapie kompilacji. | Przekazanie argumentów bezpośrednio w konstruktorze obiektu trasy (`ClocksRoute(selectedZones)`). Pełne bezpieczeństwo typów (*compile-time type safety*) bez konieczności stosowania kluczy tekstowych. |
| **Obsługa nawigacji wstecz** | Zarządzana natywnie przez system operacyjny – przycisk wstecz zdejmuje górną aktywność ze stosu systemowego, niszczy ją (`onDestroy`) i wznawia poprzednią (`onRestart` $\rightarrow$ `onResume`). | Zarządzana deklaratywnie wewnątrz kompozycji przez `NavDisplay` (`onBack = { backStack.removeLastOrNull() }`). Usunięcie klucza ze stosu stanu wywołuje rekompozycję bez niszczenia aktywności. |
| **Odporność na zmianę konfiguracji** | System odtwarza górną aktywność; dane przekazane w `Intent` zachowują swoją wartość, natomiast stan lokalny komponentów UI wymaga użycia `rememberSaveable`. | System odtwarza jedyną aktywność aplikacji. Cały stos nawigacji zarządzany przez `rememberNavBackStack` automatycznie zachowuje historię ekranów oraz ich argumenty. |
| **Skalowalność i koszt rozbudowy** | **Wysoki narzut:** każdy kolejny ekran wymaga utworzenia nowej klasy `ComponentActivity`, rejestracji w `AndroidManifest.xml`, zdefiniowania stałych dla kluczy `Intent` oraz obsługi wywołań `startActivity`. | **Minimalny narzut:** dodanie nowego ekranu sprowadza się do zdefiniowania nowej klasy trasy (`NavKey`) oraz dopisania pojedynczego bloku `entry<T>` wewnątrz `entryProvider`. |

### Zastosowanie architektury wieloaktywnościowej we współczesnych aplikacjach
Mimo że architektura *Single-Activity* z Jetpack Compose jest obecnie standardem przy budowie wewnętrznej nawigacji aplikacji, osobne aktywności pozostają niezbędne w sytuacjach, gdy ekran musi stanowić **niezależny punkt wejścia z poziomu systemu Android lub innych aplikacji**:
* **Intencje niejawne (*Implicit Intents*):** obsługa systemowego arkusza udostępniania (`ACTION_SEND`) lub otwieranie plików i odnośników z zewnętrznych źródeł.
* **Powiadomienia i skróty (*App Shortcuts*):** uruchamianie konkretnego ekranu z poziomu paska powiadomień lub ikony na ekranie głównym z dedykowanym trybem cyklu życia (`launchMode`).
* **Tryb wielu okien (*Multi-Window*) oraz *Picture-in-Picture (PiP)*:** scenariusze wymagające jednoczesnego działania i wyświetlania dwóch niezależnych okien tej samej aplikacji obok siebie.