# Météo Auto (v3.0)

Application météo inspirée de **Google Pixel Weather** & **Material You 2027 (M3 Expressive)** pour mobile et **Android Auto** (plein écran & **Split View Coolwalk**), compatible avec les **molettes rotatives** (dont **Skoda Octavia Swing 3**), pavés directionnels (`DPAD`), bouton `BACK` et **commandes au volant**.

## Arborescence du dépôt

```text
.
├── .github/workflows/android-release.yml   # Build APK signé OTA + publication GitHub Releases automatique
├── app/
│   ├── build.gradle.kts                    # versionCode = 21, versionName = "3.0", Car App Library 1.7.0
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # Permissions, uses-feature non-touch/rotary, CarAppService
│       │   ├── res/xml/automotive_app_desc.xml
│       │   └── java/com/example/
│       │       ├── MainActivity.kt         # Interception dispatchKeyEvent / dispatchGenericMotionEvent + MediaSession
│       │       ├── car/
│       │       │   ├── WeatherCarAppService.kt     # CarAppService + Session Android Auto (catégorie NAVIGATION)
│       │       │   ├── WeatherCarScreens.kt        # NavigationTemplate plein écran + Action.PAN
│       │       │   └── WeatherCarSurfaceCallback.kt # VirtualDisplay + Presentation + ComposeView (onClick/onScroll/onFling)
│       │       ├── input/
│       │       │   ├── VehicleInputController.kt   # Normalisation universelle molette / DPAD / ENTER / BACK / médias + log debug
│       │       │   └── VehicleMediaSessionManager.kt # MediaSession native pour boutons au volant
│       │       ├── data/                           # Open-Meteo API, DataStore, GPS FusedLocation
│       │       └── ui/
│       │           ├── theme/                      # Material You 2027 (Google Sans & Google Sans Flex, ExpressiveShapes)
│       │           ├── components/                 # Icônes animées, fonds météo, cartes glass avec anneau de focus
│       │           ├── screens/                    # PixelWeatherMobileScreen unifié portrait/paysage (+Debug HUD), Cities & Settings
│       │           └── viewmodel/                  # WeatherViewModel (navigation rotative + auto-scroll)
│       └── test/java/com/example/
│           └── VehicleInputControllerTest.kt       # Tests unitaires de normalisation des entrées
└── README.md
```

## Double architecture Android Auto (sans hack / 100 % conforme Google Play)

1. **Android Auto plein écran Compose (`NavigationTemplate` + `Surface`)** :
   - `WeatherCarAppService` (`androidx.car.app.category.NAVIGATION`, permissions `NAVIGATION_TEMPLATES` & `ACCESS_SURFACE`, `minCarApiLevel = 5`) → `WeatherCarHomeScreen` (`NavigationTemplate` avec `Action.PAN`).
   - `WeatherCarSurfaceCallback` crée un `VirtualDisplay` sur la `Surface` de la voiture, y attache une `Presentation` hébergeant une `ComposeView` (`LifecycleOwner`, `ViewModelStoreOwner`, `SavedStateRegistryOwner`, `OnBackPressedDispatcherOwner`) affichant exactement le même composable racine `MeteoAutoRootContent` que `MainActivity` en plein écran paysage.
   - Transmission directe de `onClick`, `onScroll` et `onFling` vers la `ComposeView` et libération complète de `Presentation` / `VirtualDisplay` lors de `onSurfaceDestroyed`.
2. **Interface unifiée téléphone & paysage Android Auto (`MainActivity` + `PixelWeatherMobileScreen`)** :
   - Affichage **100 % identique** à l'application téléphone sur Android Auto, adapté automatiquement en **paysage 2 colonnes** (héros + conseil route à gauche ; prévisions horaires, 10 jours et toutes les cartes météo Bento à droite).
   - Interception directe dans `dispatchKeyEvent` (`KEYCODE_DPAD_*`, `DPAD_CENTER`, `ENTER`, `NAVIGATE_PREVIOUS/NEXT`, `BACK`, `KEYCODE_MEDIA_*`) et `dispatchGenericMotionEvent` (`MotionEvent.ACTION_SCROLL` avec `SOURCE_ROTARY_ENCODER`, `AXIS_SCROLL`, `AXIS_VSCROLL`, `AXIS_HSCROLL`).
   - Navigation fluide entre la barre supérieure (`Villes`, `Thème`, `Actualiser`, `Paramètres`) et les sections météo avec **anneau de focus cyan haute visibilité (3 dp)** et **défilement automatique**.
   - **Mode Debug** (interrupteur discret rangé dans le menu **Villes**) affichant chaque événement brut reçu (`type`, `source`, `code`, `valeur`, `commande mappée`).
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

Toutes les versions (`v1.4` → `v1.5` → …) conservent le même `applicationId` (`com.aistudio.meteoauto.vkpqzx`), incrémentent `versionCode` de `+1` et suivent cet ordre de priorité pour garantir une signature cohérente :

1. **Secret GitHub `ANDROID_KEYSTORE_BASE64`** (recommandé — 100 % permanent, jamais supprimé lors des exports).
2. **Fichier `debug.keystore.base64`** à la racine du dépôt (empreinte SHA-256 vérifiée : `B6:51:8B:FB:CF:AE:83:27:BF:6E:B8:1F:67:39:AD:8C:7A:17:E4:AB:FB:32:74:BC:DB:C6:0E:09:08:20:3D:3A`).
3. **Cache GitHub Actions (`meteo-auto-ota-keystore-v1`)** : si les deux premiers sont absents, la clé est automatiquement générée une fois puis réutilisée entre les builds (avec un avertissement dans le résumé du workflow pour la figer définitivement dans le secret).

### Figer la signature définitivement sur GitHub (1 seule fois)
1. Encodez votre `debug.keystore` en base64 (`base64 -w0 debug.keystore`).
2. Sur GitHub : **Settings → Secrets and variables → Actions → New repository secret**.
3. Créez le secret **`ANDROID_KEYSTORE_BASE64`** avec cette chaîne base64.
4. Si un ancien APK sur le téléphone utilisait une clé différente, une seule désinstallation initiale est nécessaire ; toutes les mises à jour suivantes s'installeront directement par-dessus.
