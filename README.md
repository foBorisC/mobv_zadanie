# Otáznik – Kvízová aplikácia

Semestrálna Android aplikácia vytvorená v Kotline pomocou Jetpack Compose a Material 3. Otázky a kategórie získava z [Open Trivia Database](https://opentdb.com/). Obsahuje klasický kvíz, maratón, používateľský profil, históriu výsledkov a gamifikačné výzvy.

Rozhranie aplikácie je v slovenčine. Texty otázok a odpovedí sa preberajú z API bez prekladu.

## Funkcie

- **Profil a onboarding:** zadanie mena, výber predpripraveného avatara a neskoršia úprava profilu v nastaveniach.
- **Konfigurácia hry:** výber kategórie, náročnosti, typu otázok a herného režimu.
- **Klasický kvíz:** 10 otázok, vyhodnotenie odpovedí a výsledná štatistika.
- **Maratón:** hra do prvej nesprávnej odpovede alebo vypršania času; otázky sa dočítavajú na pozadí v dávkach po 50.
- **Časový limit:** 15 sekúnd na otázku, po vypršaní sa odpoveď vyhodnotí ako nesprávna.
- **História:** lokálne uložené hry a jednotlivé odpovede, filtrovanie podľa kategórie, radenie podľa dátumu, počtu správnych odpovedí alebo času a detail hry.
- **Sedemdňová výzva:** sledovanie po sebe idúcich dní s aspoň jednou započítateľnou hrou s úspešnosťou minimálne 80 %.
- **Osobný rekord:** sledovanie najlepšieho počtu správnych odpovedí v maratóne a oznámenie pri jeho prekonaní.
- **Notifikácie:** pripomienka nesplnenej dennej výzvy plánovaná na 17:00 miestneho času a notifikácia nového maratónskeho rekordu.
- **Zdieľanie:** odoslanie textového výsledku cez systémové zdieľanie Androidu (`Intent.ACTION_SEND`).

## Technológie

| Oblasť | Použité riešenie |
| --- | --- |
| Jazyk | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architektúra | MVVM, Repository, oddelenie balíkov `ui`, `domain` a `data` |
| Asynchrónne operácie a stav | Kotlin Coroutines, Flow, StateFlow |
| Lokálna databáza | Room, KSP, TypeConverters |
| Profil a nastavenia | DataStore Preferences |
| Sieťová komunikácia | Retrofit, Gson |
| Práca na pozadí | WorkManager |
| Poskytovanie závislostí | Manuálne zostavenie závislostí a ViewModel factory |

Verzie závislostí sú uvedené v [katalógu verzií](gradle/libs.versions.toml) a v [konfigurácii modulu aplikácie](app/build.gradle.kts).

## Architektúra

Aplikácia používa MVVM a jednosmerný tok dát. Obrazovka odovzdáva používateľské udalosti ViewModelu. ViewModel vykonáva operácie cez rozhrania Repository a vystavuje stav cez `StateFlow`. Compose obrazovky ho odoberajú pomocou `collectAsStateWithLifecycle()` a vykresľujú aktuálny stav.

Základná štruktúra balíkov v `app/src/main/java/com/example/mobv_zadanie/`:

```text
├── MainActivity.kt          # Vstupný bod a zostavenie závislostí
├── ui/
│   ├── app/                 # Načítanie profilu a rozhodnutie o onboardingu
│   ├── main/                # Hlavné taby a ich prepínanie
│   ├── profile/             # Formulár profilu a onboarding
│   ├── settings/            # Úprava profilu
│   ├── lobby/               # Konfigurácia kvízu a načítanie kategórií
│   ├── quiz/                # Hra, časovač, výsledky a zdieľanie
│   ├── history/             # Zoznam uložených hier a ich detail
│   ├── challenges/          # Výzva a osobný rekord
│   └── theme/               # Farby, typografia a téma
├── domain/
│   ├── model/               # Doménové modely a enumy
│   ├── repository/          # Rozhrania Repository
│   ├── challenge/           # Výpočet série dní: StreakCalculator
│   └── notification/        # Rozhranie oznámení po uložení výsledku
├── data/
│   ├── local/               # DataStore profilu
│   │   └── history/         # Room entity, DAO, databáza a konvertory
│   ├── remote/              # Retrofit API, DTO a vzdialený dátový zdroj
│   └── repository/          # Implementácie rozhraní Repository
└── notifications/           # Notifikácie, Worker a plánovanie pripomienok
```

Prístup k dátam je rozdelený podľa účelu:

```text
Profil:    UI → ProfileViewModel → ProfileRepository → ProfileSettingsDataSource → DataStore
Otázky:    UI → LobbyViewModel / QuizViewModel → TriviaRepository → TriviaRemoteDataSource → Retrofit
História:  UI → HistoryViewModel / ChallengesViewModel → HistoryRepository → QuizHistoryDao → Room
```

`QuizViewModel` používa `HistoryRepository` aj na uloženie dokončenej hry. Implementácie Repository mapujú sieťové DTO a databázové entity na doménové modely. Históriu sprostredkúva Repository prostredníctvom Room DAO. Worker dennej pripomienky číta profil a databázu priamo, aby vedel vykonať kontrolu aj bez otvorenej obrazovky.

Závislosti sa vytvárajú manuálne v `MainActivity` a odovzdávajú cez konštruktory a ViewModel factory. Prepínanie hlavných tabov používa stav v Compose, `rememberSaveable`, `SaveableStateHolder` a vlastné spracovanie tlačidla späť cez `BackHandler`.

## Lokálne ukladanie

### DataStore Preferences

- `user_profile`: meno, identifikátor predpripraveného avatara a príznak dokončeného onboardingu. Obrázok avatara je lokálny zdroj aplikácie; do DataStore sa ukladá jeho identifikátor.
- Nastavenia notifikácií: informácia o predchádzajúcom vyžiadaní povolenia a dátum poslednej odoslanej dennej pripomienky.

### Room databáza

Databáza `quiz_history.db` má verziu **2** a dve tabuľky. `quiz_sessions` obsahuje súhrn hry, `quiz_answers` uchováva otázky, možnosti a odpovede danej hry.

Diagram používa skutočné názvy tabuliek a uložené SQLite typy. `PK` označuje primárny kľúč a `FK` cudzí kľúč.

```mermaid
erDiagram
    quiz_sessions ||--o{ quiz_answers : obsahuje

    quiz_sessions {
        TEXT id PK
        INTEGER startedAtEpochMillis
        INTEGER categoryId "nullable"
        TEXT categoryName
        TEXT difficulty
        TEXT questionType
        TEXT gameMode
        INTEGER durationMillis
        INTEGER questionCount
        INTEGER correctCount
        INTEGER incorrectCount
        TEXT completionNote "nullable"
        INTEGER finishedAtEpochMillis
    }

    quiz_answers {
        TEXT sessionId PK, FK
        INTEGER position PK
        TEXT questionId
        TEXT questionText
        TEXT categoryName
        TEXT difficulty
        TEXT questionType
        TEXT options "JSON"
        TEXT correctOptionId
        TEXT selectedOptionId "nullable"
        INTEGER responseTimeMillis
    }
```

- **Väzba 1:N:** `quiz_answers.sessionId` odkazuje na `quiz_sessions.id`. Každá odpoveď patrí jednej hre. Pri vymazaní hry sa jej odpovede odstránia cez `ON DELETE CASCADE`.
- **Zložený primárny kľúč odpovede:** kombinácia `sessionId` a `position`, teda hra a poradie otázky.
- **Indexy:** `startedAtEpochMillis`, `correctCount` a `durationMillis` v tabuľke hier; `sessionId` a `categoryName` v tabuľke odpovedí.
- **TypeConverters:** enumy sa ukladajú ako text a zoznam možností `List<AnswerOption>` ako JSON cez Gson. Jednotlivé možnosti preto nemajú samostatnú tabuľku.
- **Atomický zápis:** `QuizHistoryDao.saveGame()` v jednej transakcii uloží hru aj odpovede a vyhodnotí prípadné prekonanie maratónskeho rekordu. Opakované uloženie rovnakého ID hry nevytvorí duplicitný záznam.
- **Reaktívne čítanie:** DAO vystavuje históriu, detail hry a podklady pre výzvy cez `Flow`. Detail spája hru s odpoveďami pomocou `@Relation` a `@Transaction`.
- **Migrácia 1 → 2:** pridáva `finishedAtEpochMillis` s predvolenou hodnotou `0` a zachováva existujúce záznamy. Pri starších hrách sa na výpočet výzvy použije čas začiatku.
- **Export schémy:** JSON schémy databázy sú v [app/schemas](app/schemas/).

## API a herná logika

Retrofit používa základnú adresu `https://opentdb.com/` a tieto endpointy:

| Endpoint | Účel |
| --- | --- |
| `api_category.php` | Zoznam kategórií |
| `api.php` | Otázky podľa počtu, kategórie, náročnosti, typu a prípadného tokenu |
| `api_token.php?command=request` | Vytvorenie tokenu pre maratón |

Repository prevádza DTO na doménové modely, dekóduje HTML entity a náhodne zamieša možnosti odpovedí. Vzdialený dátový zdroj serializuje požiadavky cez `Mutex` a medzi dokončením požiadavky a ďalším volaním necháva odstup aspoň 5,1 sekundy.

Klasický režim načíta 10 otázok. Maratón používa token relácie a dávky po 50 otázkach, aby sa už vydané otázky v rovnakej relácii neopakovali. Ďalšia dávka sa začne dočítavať pri zásobe najviac 15 nasledujúcich otázok. Ak sa zásoba minie, hra čaká na dočítanie bez spusteného časovača novej otázky.

Časovač otázky sa spúšťa po zobrazení otázky a možností. Každá odpoveď má vlastný čas v milisekundách. **Celkový čas hry je súčet časov odpovedania**; nezahŕňa spätnú väzbu medzi otázkami ani načítavanie dát.

## Výzvy a notifikácie

### Sedemdňová výzva

Započítateľná je dokončená klasická hra s 10 otázkami alebo maratón, pokiaľ má úspešnosť aspoň 80 % a nemá poznámku o mimoriadnom ukončení. Pre jeden deň stačí jedna taká hra.

`StreakCalculator` prevádza časy dokončenia na kalendárne dni v miestnom časovom pásme, odstráni duplicity a spočíta súvislú sériu. Ak dnešná hra ešte nie je splnená, séria sa počíta od včerajška, takže sa počas aktuálneho dňa predčasne neresetuje. Chýbajúci deň súvislú sériu preruší.

### Osobný rekord a pripomienky

Maratónsky rekord je najvyšší počet správnych odpovedí v maratóne bez poznámky o mimoriadnom ukončení. Pri uložení sa porovná s predchádzajúcim maximom a pri prekonaní sa zobrazí oznámenie v aplikácii a podľa povolenia aj systémová notifikácia.

Dennú pripomienku zabezpečuje WorkManager pomocou nadväzujúcich jednorazových úloh. Cieľový čas je **17:00 miestneho času**. Worker pred odoslaním overí existenciu profilu, povolenie notifikácií, dnešné splnenie výzvy a to, či už pripomienka nebola odoslaná. Kliknutie na notifikáciu otvorí tab výziev.

## Spustenie projektu

1. Otvoriť koreň projektu v Android Studiu s podporou použitého Android Gradle Pluginu. Jeho verzia je v `gradle/libs.versions.toml`.
2. Nainštalovať Android SDK Platform **37**, použiť kompatibilný Gradle JDK a dokončiť Gradle Sync.
3. Vytvoriť emulátor alebo pripojiť zariadenie s **Androidom 13 / API 33 alebo novším**.
4. Spustiť modul `app`.

Projekt používa `minSdk = 33`, `compileSdk = 37` a `targetSdk = 37`. Cesta k lokálnemu Android SDK sa nastavuje v `local.properties` alebo cez Android Studio. Na stiahnutie závislostí a načítanie kategórií a otázok je potrebný internet. API kľúč sa nevyžaduje. Už uložený profil a história sú dostupné lokálne.

Aplikácia deklaruje oprávnenia `INTERNET` a `POST_NOTIFICATIONS`. Povolenie systémových notifikácií si vyžiada za behu aplikácie.

## Zostavenie a inštalácia APK

V PowerShelli v koreňovom priečinku projektu:

```powershell
.\gradlew.bat assembleDebug
```

Výsledné debug APK sa vytvorí na ceste:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Na pripojené zariadenie alebo spustený emulátor ho možno nainštalovať cez Android SDK Platform-Tools:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Pred odovzdaním treba zostaviť APK z finálnej verzie zdrojového kódu a overiť ho na zariadení alebo emulátore. APK sa odovzdáva spolu so zdrojovým kódom podľa pokynov zadania.

## Screenshoty

### Konfigurácia kvízu

<img src="screenshots/Screenshot%202026-12-02%20220205.png" alt="Screenshot 1" width="320">

### Konfigurácia kvízu

<img src="screenshots/Screenshot%202026-12-02%20220351.png" alt="Screenshot 2" width="320">

### Nedostatočný počet otázok pre maratón

<img src="screenshots/Screenshot%202026-12-02%20220411.png" alt="Screenshot 3" width="320">

### Výsledok maratónu a rekord

<img src="screenshots/Screenshot%202026-12-02%20220516.png" alt="Screenshot 4" width="320">

### Zdieľanie výsledku

<img src="screenshots/Screenshot%202026-12-02%20220531.png" alt="Screenshot 5" width="320">

### Notifikácia o rekorde

<img src="screenshots/Screenshot%202026-12-02%20220726.png" alt="Screenshot 6" width="320">

### Nastavenie profilu

<img src="screenshots/Screenshot%202026-12-02%20220739.png" alt="Screenshot 7" width="320">

### Výzvy

<img src="screenshots/Screenshot%202026-12-02%20220745.png" alt="Screenshot 8" width="320">

### História

<img src="screenshots/Screenshot%202026-12-02%20220751.png" alt="Screenshot 9" width="320">

