# RE:MIX HOLY — Architektur- & Kontext-Dokumentation

> **Stand:** Nach Code-Review + Bugfix-Runde (siehe Kapitel 8).
> Diese Dokumentation beschreibt den **tatsächlichen Code-Stand** und ersetzt die vorherige Version, die einen älteren App-Entwurf beschrieb (andere Flavors, andere Badges, andere Dateinamen).

## 1. Zweck & Vision

**RE:MIX HOLY** ist die Companion-App für die **HOLY Deluxe Box** (HOLY Energy, Iced Tea, Hydration, Milkshakes) für **zwei Tester gleichzeitig** (z. B. Alex ⚡ & Sarah 💖). Kernideen:

1. **Dual-User-Symmetrie:** Beide Tester bewerten jede Sorte unabhängig (0–10 in 0,1er-Schritten) mit eigenen Tasting-Notizen. Die App berechnet Team-Durchschnitt, Meinungs-Differenz („Match Score") und den größten Geschmacksstreit.
2. **Vorrats-Tracking:** Sachet-Zähler pro Sorte mit Haptik-Feedback; „Must-Buy"-Markierung, wenn beide ≥ 8.0 vergeben.
3. **Mixology Lab:** 2-Flavor-Hybrid-Rezepte mit Ratio-Slider (z. B. 70/30), Farb-Blending-Engine, eigenen Namen und Bewertung.
4. **Gamification:** 6 Badges mit Konfetti + Haptik beim Freischalten.
5. **Wrapped:** Story-Player im Spotify-Wrapped-Stil auf dem Wrapped-Tab.
6. **Offline-First Sync:** Lokale SQLite-Datenbank (Room); optionaler Sync zu Google Sheets über ein Google Apps Script (kostenlos, ohne eigenen Server).

## 2. Design-System

### 2.1 Theme: Cyberpunk Neon Gamer Bar (Dark Mode)

| Farbname | Hex | Verwendung |
|---|---|---|
| `DarkBackground` | `#0A0A0F` | App-Hintergrund |
| `DarkSurface` | `#13131D` | Bottom-Nav, Cards |
| `DarkSurfaceCard` | `#1B1B2A` | Kartenflächen |
| `DarkSurfaceVariant` | `#26263B` | Inputs, Dialog-Hintergründe |
| `BorderDark` | `#2A2A40` | Rahmen |
| `NeonGreen` | `#00FF88` | HOLY-Signaturfarbe, aktive Auswahl, Buttons |
| `NeonCyan` | `#00E5FF` | User 1, Hydration-Akzent |
| `NeonYellow` | `#FFD600` | Scores, Trophäen |
| `NeonPink` | `#FF66B2` | User 2, Mixology-Akzent |
| `NeonOrange` | `#FF7A00` | Warnungen, Deluxe-Badge |
| `NeonPurple` | `#A855F7` | Reserve |
| `TextPrimary/Secondary/Muted` | `#FFF` / `#B0B0C4` / `#6B6B80` | Text-Hierarchie |

Kategorie-Akzente: `EnergyAccent #00FF88`, `HydrationAccent #00E5FF`, `IcedTeaAccent #FFD600`, `MilkshakeAccent #FF66B2`.

### 2.2 Typografie & Layout
- Material 3, 8dp-Raster, `widthIn(max = 600.dp)`-Zentrierung für Tablets.
- 48dp-Mindest-Touch-Targets, durchgängig Haptik (`rememberHaptics()`).
- Edge-to-Edge (`enableEdgeToEdge()`), Scroll-Padding, LazyColumn mit Keys.

## 3. Flavor-Katalog (29 Sorten — echter Code-Stand)

`HolyFlavorsCatalog.ALL_FLAVORS` (in `HolyFlavor.kt`):

**ENERGY (11, alle 160 mg Koffein):** Raspberry Raptor 🦖 `#FF2A6D` · Citrus Cobra 🐍 `#CCFF00` · Strawberry Shark 🦈 `#FF3366` · Fruity Frog 🐸 `#00FF88` · Pomegranate Piranha 🐟 `#C70039` · Watermelon Whale 🐳 `#00F0FF` · Apple Alligator 🐊 `#76FF03` · Mojito Macaw 🦜 `#00E676` · Daiquiri Dolphin 🐬 `#FF4081` · Caipirinha Crab 🦀 `#C6FF00` · Colada Capybara 🥥 `#FFD54F`

**HYDRATION (7, 0 mg Koffein):** Coconut 🥥 · Lemon 🍋 · Pear 🍐 · Pineapple 🍍 · Sour Cherry 🍒 · Strawberry Kiwi 🥝 · White Peach 🍑

**ICED TEA (6, 25–45 mg Koffein):** Lime x Mint x Matcha x Green Tea 🍵 · Acai x Hibiscus Tea 🫐 · Apple x Green Tea 🍏 · Mango x Passion Fruit x Black Tea 🥭 · Raspberry x Vanilla x Hibiscus Tea 🌸 · Lemon Honey x Black Tea 🍋

**MILKSHAKE (5, 0 mg Koffein):** Vanilla 🍦 · Banana 🍌 · Hazelnut 🌰 · Caramel 🍮 · Strawberry 🍓

**Legacy-Mapping:** `getFlavorById()` / `getOldFlavorId()` übersetzen alte Flavor-IDs (z. B. `cherry` → `sour_cherry`) für Sync-Kompatibilität.

## 4. Architektur (Datei-für-Datei)

```
app/src/main/java/com/example/
├── MainActivity.kt            # Edge-to-Edge, 4 Tabs, globale Dialoge/Konfetti
├── data/
│   ├── local/
│   │   ├── Entities.kt         # 5 Room-Entities
│   │   ├── AppDao.kt           # 5 DAOs (Flow + Sync-Varianten)
│   │   ├── AppDatabase.kt      # Room DB v2, idempotentes Seeding
│   │   └── SyncConfigStore.kt  # DataStore: URL+Key persistent (FIX-5)
│   ├── model/
│   │   ├── HolyFlavor.kt       # Katalog + FlavorCategory-Enum (inkl. MILKSHAKE)
│   │   └── BadgeModel.kt       # BadgeCatalog (6 Badges)
│   ├── remote/
│   │   ├── SyncModels.kt       # DTOs (RatingDto, MixDto, …)
│   │   └── SheetsSyncService.kt# OkHttp-Client, pushAndPull/fetchOnly
│   └── repository/
│       └── HolyRepository.kt   # FlavorUiModel, Analytics, Achievements, Sync
├── ui/
│   ├── components/             # siehe Tabelle unten
│   ├── screens/                # Leaderboard, Mixology, Analytics, Achievements
│   ├── theme/                  # Color.kt, Theme.kt, Type.kt
│   ├── util/HapticUtil.kt      # rememberHaptics()
│   └── viewmodel/HolyViewModel.kt
google_apps_script/Code.js      # Kanonisches Apps-Script-Backend (5 Sheets)
install_to_phone.sh / .bat      # 1-Klick-ADB-Installation
.github/workflows/build_and_release.yml
app-debug.apk                   # Fertiges Debug-APK
```

### 4.1 Data Layer

- **`Entities.kt`:** `FlavorRatingEntity` (PK `flavorId`), `FlavorInventoryEntity` (PK `flavorId`), `MixRecipeEntity` (auto-PK), `AchievementEntity` (auto-PK), `UserProfileEntity` (PK `userId`).
- **`AppDao.kt`:** Je DAO reaktive `Flow`-Queries + synchrone `List`-Varianten für Seeding/Sync. Ratings/Inventory/Profile mit `REPLACE`, Achievements mit `IGNORE`.
- **`AppDatabase.kt`:** v2, `fallbackToDestructiveMigration()`. `onCreate` seedet 29 Flavors + Default-Profile; `onOpen` gleicht Katalog ab (idempotent, `Dispatchers.IO`). Zeitstempel als echte UTC (`Instant`, FIX-9).
- **`SyncConfigStore.kt` (neu):** Preferences-DataStore (`sync_config`) für Web-App-URL + API-Key — Konfiguration überlebt App-Neustarts.

### 4.2 Repository (`HolyRepository.kt`)

- **`FlavorUiModel`:** kombiniert Flavor + Rating + Inventory; berechnet `averageScore`, `isMustBuy` (beide ≥ 8.0), `sachetsConsumed`, `opinionAgreementTitle`, `moreDetailedReviewer`.
- **`AnalyticsUiModel`:** Match-Score (1 − ΣΔ/10n), größter Streit, Kategorie-Durchschnitte/-Fortschritt, Top-3, Must-Buy-Liste, Verbrauch.
- **Sync:** `syncWithGoogleSheets(url, key)` → Push via POST, Pull-Antwort wird lokal gemerged. **FIX-4:** Mixes & Achievements werden vor dem Insert dedupliziert (Signatur `name|A|B` bzw. `user|badge`), damit kein Sync-Duplikat entsteht.

### 4.3 ViewModel (`HolyViewModel.kt`)

- **`ActiveUser`:** `USER_1 / USER_2 / DUAL`.
- **`SortOption`:** `RATING_DESC`, `MOST_DRANK`, `REORDER_PRIORITY`, `DISAGREEMENT`, `ALPHABETICAL`.
- StateFlows für Filter, Suche, Must-Buy-Toggle, Sync-Zustand, Badge-Banner.
- **FIX-5:** lädt beim Start die gespeicherte Sync-Config aus dem DataStore; `setSyncConfig()` persistiert sofort.

### 4.4 UI

**Tabs (`MainActivity.kt`):** Leaderboard · Mixology · Wrapped (= AnalyticsScreen mit Story-Modus) · Badges.

| Datei | Composable | Aufgabe |
|---|---|---|
| `FlavorCard.kt` | `FlavorCard` | Karte: Emoji, Name, beide Scores, Differenz-Flag, Vorrat-±, Öffner |
| `TastingDetailDialog.kt` | `TastingDetailDialog` | Deep-Taste-Analytics, 2 Slider + 2 Notizfelder, Sachet-±, Speichern |
| `SyncDialog.kt` | `SyncDialog` | URL+Key-Eingabe, Sync-Trigger, kopierbares Apps-Script |
| `ProfileSettingsDialog.kt` | `ProfileSettingsDialog` | Namen, Avatare, Lieblingskategorie |
| `ShoppingListSheet.kt` | `ShoppingListDialog` | Einkaufsliste (Must-Buy + leer) mit Copy-to-Clipboard |
| `AnalyticsHeaderBanner.kt` | `AnalyticsHeaderBanner` | Match-Gauge, Top-Flavor, Must-Buy-Toggle |
| `CategoryChips.kt` | `LargeCategoryFilter` | Kategorie-Chips mit Fortschritt („8/15 getestet") |
| `WrappedStoryPlayer.kt` | `WrappedStoryPlayer` | Story-Player (manuelle Navigation) |
| `ConfettiEffect.kt` | `ConfettiOverlay`, `BadgeUnlockedBanner` | Partikel-Overlay + Unlock-Banner |
| `AchievementsDialog.kt` | `AchievementsDialog` | Badge-Detail-Dialog |

**Screens:** `LeaderboardScreen` (Suche/Sort/Filter), `MixologyScreen` (Blending, Ratio, Rezeptliste, **FIX-6: Validierung**), `AnalyticsScreen` (Statistiken + Story-View), `AchievementsScreen` (6 Badges, locked/unlocked).

### 4.5 Badges (`BadgeModel.kt` — 6 Stück)

| ID | Titel | Bedingung |
|---|---|---|
| `first_sip` | Erster Schluck 🥤 | 1 Sorte bewertet |
| `tasting_pro` | Tasting Pro 🥇 | 10 Sorten bewertet |
| `energy_overload` | Energy Overload ⚡ | alle 11 Energy |
| `tea_master` | Tea Sommelier 🍵 | alle 6 Iced Teas |
| `master_mixologist` | Mixologist 🧪 | erstes Rezept |
| `deluxe_box_conquered` | Deluxe Master 👑 | alle 29 |

Trigger-Logik in `HolyRepository.checkAndTriggerAchievements()` — prüft vorhandene Badge-IDs, daher keine Duplikate.

## 5. Google Sheets Sync (Apps Script)

**Kanonische Datei: `google_apps_script/Code.js`** — identisch eingebettet im `SyncDialog` (Single Source of Truth, FIX-2).

- **5 Sheets:** `ratings`, `inventory`, `mixes`, `achievements`, `profiles`.
- **Endpoints:** `doGet` (Pull), `doPost` (Push; Actions `sync_all`, `update_rating`, `update_inventory`, `save_mix`, `unlock_achievement`, `update_profiles`).
- **Auth:** Shared Secret via Query/Header/Body. Key aus Script-Property `API_KEY`, sonst `DEFAULT_API_KEY`. **FIX-8:** Bei konfiguriertem Custom-Key funktioniert der Default-Key nicht mehr.
- **Hinweis (FIX-7):** Apps Script `TextOutput` kann keine HTTP-Statuscodes setzen — Fehler laufen über das JSON-Feld `status: "error"` (von der App geprüft).
- **Deployment:** sheets.new → Erweiterungen → Apps Script → Code einfügen → Bereitstellen → Web-App → „Ich" / „Jeder" → URL in die App eintragen.

## 6. Build & Deployment

- **APK:** `app-debug.apk` liegt fertig im Projekt-Root (Debug-signiert).
- **1-Klick-Install:** `install_to_phone.sh` (Linux/macOS) bzw. `.bat` (Windows). Suchen ADB, laden bei Bedarf Platform-Tools, `adb install -r -d -g`. **FIX-1:** Auto-Launch nutzt korrektes Package `com.aistudio.remixholy.tasting`.
- **CI (`.github/workflows/build_and_release.yml`):** JDK 17, `gradle assembleDebug`, Artifact-Upload. **FIX-3:** nutzt `gradle` direkt (Repo enthält keinen Gradle Wrapper).
- **Lokal bauen:** Android Studio öffnen → Projekt importieren → `.env` mit `GEMINI_API_KEY` anlegen (nur nötig, falls Gemini-Features aktiviert werden) → Run.
- `applicationId = com.aistudio.remixholy.tasting`, minSdk 24, targetSdk 36, Kotlin 2.2.10, AGP 9.1.1.

## 7. Sicherheits- & Risiko-Hinweise

| Thema | Status |
|---|---|
| Manifest-Permissions | Nur `INTERNET` + `VIBRATE` — minimal |
| Sync-Key | `REMIX_HOLY_SECRET_2026` ist als Default hardcodiert (APK + Script). Für Privatnutzung ok; für echte Absicherung eigenen Key per Script-Property setzen und App-Feld ausfüllen |
| Datenbank-Migration | `fallbackToDestructiveMigration()` — bei Schema-Upgrade werden lokale Daten gelöscht (v1-akzeptiert) |
| Netzwerk | OkHttp mit 20s-Timeouts, alle Calls auf `Dispatchers.IO` |
| Apps Script | „Access: Anyone" + Shared Secret = Basis-Schutz, kein vollwertiger Auth-Mechanismus |

## 8. Fix-Changelog (Review vom 2026-08-18)

| # | Fix | Datei(en) |
|---|---|---|
| 1 | Auto-Launch-Paketname `…kxmpzq` → `…tasting` | `install_to_phone.sh`, `.bat` |
| 2 | Code.js kanonisiert (Profiles-Sheet, upsertProfiles, doGet/doPost inkl. Profiles) + SyncDialog eingebettete Version synchronisiert | `Code.js`, `SyncDialog.kt` |
| 3 | CI nutzt `gradle` statt fehlendem `./gradlew` | `build_and_release.yml` |
| 4 | Sync-Dedupe für Mixes & Achievements (keine Duplikate mehr) | `HolyRepository.kt` |
| 5 | Sync-Config (URL+Key) persistent via Preferences DataStore | `SyncConfigStore.kt` (neu), `HolyViewModel.kt`, `build.gradle.kts` |
| 6 | Mixology-Validierung: gleiche Sorte 2× und Rating 0 werden blockiert | `MixologyScreen.kt` |
| 7 | `jsonResponse` dokumentiert (Apps Script kann keine HTTP-Statuscodes setzen) | `Code.js` |
| 8 | `validateApiKey`-Fallback-Lücke geschlossen | `Code.js` |
| 9 | Echte UTC-Timestamps (`Instant` statt Fake-`Z`) | `AppDatabase.kt`, `HolyRepository.kt` |
| 11 | „von 2 Tütchen" → `flavor.defaultSachets` | `TastingDetailDialog.kt` |
| 13 | Diese Dokumentation vollständig regeneriert (war vorher veraltet) | `APP_CONTEXT_DOCUMENTATION.md` |
