# Météo Auto (v1.4)

Application météo inspirée de **Google Pixel Weather** & **Material You 2027 (M3 Expressive)** pour mobile et **Android Auto**, compatible avec les **molettes rotatives** (dont **Skoda Octavia Swing 3**), pavés directionnels (`DPAD`), bouton `BACK` et **commandes au volant**.

## Arborescence du dépôt

```text
.
├── .github/workflows/android-release.yml   # Build APK signé OTA + publication GitHub Releases automatique
├── app/
│   ├── build.gradle.kts                    # versionCode = 5, versionName = "1.4", Car App Library 1.7.0
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # Permissions, uses-feature non-touch/rotary, CarAppService
│       │   ├── res/xml/automotive_app_desc.xml
│       │   └── java/com/example/
│       │       ├── MainActivity.kt         # Interception dispatchKeyEvent / dispatchGenericMotionEvent + MediaSession
│       │       ├── car/
│       │       │   ├── WeatherCarAppService.kt     # CarAppService + Session Android Auto
│       │       │   ├── WeatherCarScreens.kt        # PaneTemplate & ListTemplate (ParkedOnlyOnClickListener, OnBackPressedCallback, ConstraintManager)
│       │       │   └── WeatherCarSurfaceCallback.kt # SurfaceCallback pan/zoom/fling/click prêt pour carte
│       │       ├── input/
│       │       │   ├── VehicleInputController.kt   # Normalisation universelle molette / DPAD / ENTER / BACK / médias + log debug
│       │       │   └── VehicleMediaSessionManager.kt # MediaSession native pour boutons au volant
│       │       ├── data/                           # Open-Meteo API, DataStore, GPS FusedLocation
│       │       └── ui/
│       │           ├── theme/                      # Material You 2027 (Outfit + DM Sans + Figtree, ExpressiveShapes)
│       │           ├── components/                 # Icônes animées, fonds météo, cartes glass avec anneau de focus
│       │           ├── screens/                    # PixelWeatherMobileScreen, AutoCockpitScreen (+Debug HUD), Cities & Settings
│       │           └── viewmodel/                  # WeatherViewModel (machine à états focus 2D + auto-scroll)
│       └── test/java/com/example/
│           └── VehicleInputControllerTest.kt       # Tests unitaires de normalisation des entrées
└── README.md
```

## Double architecture Android Auto (sans hack / 100 % conforme Google Play)

1. **Android Auto natif (Car App Library 1.7.0)** :
   - `WeatherCarAppService` (`androidx.car.app.category.WEATHER`) → `WeatherCarSession` → `WeatherCarHomeScreen` (`PaneTemplate`), `WeatherCarForecastScreen` (`ListTemplate`), `WeatherCarCitiesScreen` (`ListTemplate`).
   - L'hôte Android Auto gère nativement le focus rotatif (Skoda Swing 3, MMI, iDrive) sur `ActionStrip` et les `Row`.
   - Respect de `ConstraintManager.CONTENT_LIMIT_TYPE_LIST` (sécurité en conduite) et utilisation de `ParkedOnlyOnClickListener` pour ouvrir l'app téléphone.
   - `OnBackPressedCallback` explicite sur chaque écran.
2. **Cockpit Compose projeté (`MainActivity` + `AutoCockpitScreen`)** :
   - Interception directe dans `dispatchKeyEvent` (`KEYCODE_DPAD_*`, `DPAD_CENTER`, `ENTER`, `NAVIGATE_PREVIOUS/NEXT`, `BACK`, `KEYCODE_MEDIA_*`) et `dispatchGenericMotionEvent` (`MotionEvent.ACTION_SCROLL` avec `SOURCE_ROTARY_ENCODER`, `AXIS_SCROLL`, `AXIS_VSCROLL`, `AXIS_HSCROLL`).
   - Machine à états focus 2D : `SIDEBAR` ↔ `CONTENT` ↔ `HEADER` avec **anneau de focus cyan haute visibilité (3 dp)**, zoom subtil et **défilement automatique**.
   - **Mode Debug** (interrupteur discret rangé dans le menu **Villes** sur mobile et dans l'onglet **Villes** d'Android Auto) affichant chaque événement brut reçu (`type`, `source`, `code`, `valeur`, `commande mappée`).
3. **Commandes au volant (`VehicleMediaSessionManager`)** :
   - `MediaSession` native Android : `onSkipToNext` / `onSkipToPrevious` changent de ville enregistrée, `onPlay` / `onPause` actualisent la météo.

## Guide de test reproductible sans voiture (Desktop Head Unit — DHU)

### 1. Installer et préparer DHU
- Dans Android Studio : **SDK Manager → SDK Tools → Android Auto Desktop Head Unit Emulator**.
- Activez le **Mode développeur** dans Android Auto sur votre téléphone puis **Démarrer le serveur d'unité principale**.

### 2. Lancer DHU via ADB

```bash
# 1. Rediriger le port du serveur Android Auto
adb forward tcp:5277 tcp:5277

# 2. Lancer le Desktop Head Unit (Linux/macOS)
"$ANDROID_HOME/extras/google/auto/desktop-head-unit" -c rotary.ini

# (Windows PowerShell)
# & "$env:LOCALAPPDATA\Android\Sdk\extras\google\auto\desktop-head-unit.exe" -c rotary.ini
```

Exemple minimal de `rotary.ini` pour activer le contrôleur rotatif et le pavé directionnel :

```ini
[general]
touch = true
controller = true
resolution = 1280x720
dpi = 160
```

### 3. Raccourcis clavier / commandes console DHU

| Action physique véhicule | Commande console DHU | Raccourci clavier DHU |
| --- | --- | --- |
| Rotation molette droite (CW) | `dpad rotate 1` | `1` ou `Scroll` bas |
| Rotation molette gauche (CCW) | `dpad rotate -1` | `2` ou `Scroll` haut |
| Nudge Haut / Bas / Gauche / Droite | `dpad up` / `down` / `left` / `right` | Flèches `↑` `↓` `←` `→` |
| Appui molette / Validation (OK) | `dpad click` | `Entrée` / `Espace` |
| Bouton Retour (BACK) | `back` | `Échap` ou `Backspace` |
| Volant Suivant (ville suivante) | `media next` | `Ctrl + →` |
| Volant Précédent (ville précédente) | `media prev` | `Ctrl + ←` |
| Volant Lecture / Pause (actualiser) | `media playpause` | `Ctrl + Espace` |

### 4. Compiler & lancer les tests unitaires

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Checklist avant test sur véhicule réel (Skoda Octavia Swing 3 & autres)

- [ ] **Focus visuel** : vérifier que l'anneau cyan de sélection est lisible de jour comme de nuit et suit immédiatement chaque cran de la molette.
- [ ] **Navigation inter-zones** : passer sans blocage entre barre latérale (`Météo`, `Heures`, `10 j.`, `Villes`), cartes de contenu et boutons d'en-tête.
- [ ] **Auto-scroll** : vérifier que les éléments hors champ (heures, villes) défilent automatiquement dans la zone visible.
- [ ] **Bouton BACK** : `CONTENT` → `SIDEBAR` → `Météo` → sortie propre sans fermeture brutale.
- [ ] **Tactile + physique combinés** : toucher une carte met bien à jour le focus rotatif et ne le désynchronise pas.
- [ ] **Mode Debug** : activer le HUD debug sur le véhicule réel (Swing 3) pour confirmer le `source` et le `code` exacts envoyés par la molette.
- [ ] **Reconnexion USB / Sans fil** : débrancher/rebrancher le téléphone et vérifier que la ville active, les unités et la `MediaSession` reprennent correctement.
- [ ] **Limites de conduite** : vérifier qu'aucune liste Car App Library ne dépasse la limite `ConstraintManager` en mouvement et que les actions téléphone sont protégées par `ParkedOnlyOnClickListener`.

## Signature unique OTA (mises à jour sans désinstaller)

Toutes les versions (`v1.4` → `v1.5` → …) conservent le même `applicationId` (`com.aistudio.meteoauto.vkpqzx`), incrémentent `versionCode` de `+1` et sont signées avec le **même certificat permanent** (décodé depuis `debug.keystore.base64` ou, si configuré, le secret GitHub `ANDROID_KEYSTORE_BASE64`).

- **Empreinte SHA-256 vérifiée par CI** : `B6:51:8B:FB:CF:AE:83:27:BF:6E:B8:1F:67:39:AD:8C:7A:17:E4:AB:FB:32:74:BC:DB:C6:0E:09:08:20:3D:3A`
- Le workflow GitHub Actions refuse de publier un APK si le keystore est absent ou si son empreinte SHA-256 ne correspond pas (plus aucune génération aléatoire de clé).
- Si un ancien APK installé sur le téléphone provenait d'une clé différente, une seule désinstallation initiale est nécessaire pour adopter définitivement cette signature unique.
