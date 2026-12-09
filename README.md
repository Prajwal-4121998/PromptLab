# PromptLab

PromptLab is an Android playground app demonstrating modern on-device AI engineering patterns with Gemini and Firebase AI Logic.
It features streaming prompt playground, interactive sampling controls, code roasting, mock technical interviews, and AI Crorepati quiz games.
Built with Jetpack Compose, Material 3, Navigation 3, Kotlin Coroutines, and clean architecture without hardcoded API keys.

## Features by Day

- **Day 1**: Token counting and Gemini API integration with sealed UI state handling.
- **Day 2**: Real-time response streaming, TTFT/total time metrics, and streaming cancellation.
- **Day 3**: Interactive sampling playground (Temperature, Top-K, Top-P) with probability visualization.
- **Day 4**: Code roasting feature with custom persona styles, code parsing, and structured scoring.
- **Day 5**: AI-driven mock technical interviewer with question progression and scorecard evaluation.
- **Day 6**: AI Crorepati quiz game with structured JSON schemas, topic selection, and 50:50 / Ask AI lifelines.
- **Day 7**: Centralized AI error handling, retry policies, offline checks, debounced interactions, and Firebase App Check.

## Architecture

- **Modules**: Single `:app` module with feature-first package organization (`chat`, `sampling`, `roast`, `interview`, `quiz`, `navigation`, `core`).
- **Layers**:
  - `ui/`: Stateless Compose UI components and previews.
  - `viewmodel/`: MVI state management and event handling.
  - `domain/`: Pure Kotlin business logic, rules, and data classes (no Android or Firebase imports).
  - `data/`: Firebase AI Logic model calls, parsers, and engines.
- **Data Layer Isolation**: Firebase dependencies live strictly inside `data/`; `domain/` and `ui/` never import Firebase types.
- **Shared Layer (`core/ai`)**: Centralized error mapping (`toAiError`), retry loops with exponential backoff and jitter (`withRetry`), network monitoring, and timeout enforcement.

## AI Engineering Notes

- **JSON Schema + Validation (Day 6)**: Enforces structured outputs using Gemini `responseSchema` with fallback retries and domain rule validation (`QuestionRules`).
- **Retry Policy**: 3 retry attempts with 1s initial delay and 2s subsequent delay plus random jitter.
- **Timeout Limits**: 30s timeout on standard AI model calls; 45s deadline for full quiz generation batch requests.
- **Offline Pre-Check**: Fast failure before network requests via `AndroidNetworkMonitor`.
- **Firebase App Check**: Configured with `DebugAppCheckProviderFactory` in debug and `PlayIntegrityAppCheckProviderFactory` in release, running in monitoring mode (not enforced).

## Setup

1. Create a Firebase project and register package `com.example.promptlab`.
2. Enable Firebase AI Logic with the Gemini Developer API in Firebase Console.
3. Place `google-services.json` inside the `app/` directory.
4. App Check Debug Token: Obtain the debug token from Logcat (`APPCHECK | token=...`) on first launch and register it under Firebase Console -> App Check.

### Gradle Commands (PowerShell)

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
```

## Testing

Run unit tests across all features:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Includes 166 unit tests covering domain rules, ViewModels, parsers, and error mapping.

## Known Issues

- Wrong model name shows a generic message
- Some quiz questions can be loosely worded
- Chat long reply (30 s or more) timeout is not tested
- App Check is not enforced and Play Integrity is not registered yet
- Open cleanup list (footer font size, 3 missing quiz ViewModel tests, own message for UnsupportedUserLocation)

## Screenshots

- ![Chat Screen](docs/screenshots/chat.png)
- ![Sampling Playground](docs/screenshots/sampling.png)
- ![Code Roast](docs/screenshots/roast.png)
- ![Mock Interview](docs/screenshots/interview.png)
- ![AI Crorepati Quiz](docs/screenshots/quiz.png)
