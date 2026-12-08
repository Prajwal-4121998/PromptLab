# Day 07 Step 4b Report

## What was built
- Created PromptLabApplication extending Application and registered it in AndroidManifest.xml.
- Installed Firebase App Check with DebugAppCheckProviderFactory for debug builds and PlayIntegrityAppCheckProviderFactory for release builds.
- Added background App Check token retrieval for debug validation and logging startup provider state.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| PromptLabApplication.kt | app | Initializes Firebase App Check provider factory and token fetch | AppContextHolder.kt |
| AndroidManifest.xml | manifest | Registers PromptLabApplication in application tag | None |

## HLD
```mermaid
flowchart TD
   app[PromptLabApplication] --> appcheck[Firebase App Check]
   appcheck --> debug[Debug Provider]
   appcheck --> play[Play Integrity Provider]
```

## LLD
```mermaid
classDiagram
   class PromptLabApplication {
      +onCreate()
   }
   class FirebaseAppCheck {
      +installAppCheckProviderFactory()
      +getAppCheckToken()
   }
   PromptLabApplication --> FirebaseAppCheck
```

## Data flow
Application.onCreate -> Firebase App Check initialization -> Provider Factory installation -> Token request

## Concepts learned
- AI: Securing AI model requests against abuse using Firebase App Check attestation tokens.
- OOP: Extending Android Application lifecycle class to configure app-wide service singletons.
- Android engineering: Differentiating security providers between debug development builds and production release builds.

## Decisions and doubts
- Enabled buildConfig = true in buildFeatures to allow checking BuildConfig.DEBUG. Not verified on physical device.

## Confirm in the app
1. Run `.\gradlew.bat assembleDebug` to verify successful compilation.
2. Check Logcat for "APPCHECK | provider=debug" and "APPCHECK | token=ok".
3. Find the debug secret printed in Logcat by Firebase App Check debug provider upon first launch.

## Next, in the console
1. Register the debug secret token under Firebase Console -> App Check.
2. Watch App Check metrics and request traffic.
3. Do NOT press Enforce until the app is live on Google Play.
