# Day 07 Step 4a Report

## What was built
- Built shared AiError classification, retry policy with jitter, offline check, and 30s timeout request options.
- Wired error handling and retry logic into Interview, Quiz, Roast, and Chat data sources and ViewModel call sites.
- Added comprehensive unit tests for exception mapping, retry attempts, jitter, and offline pre-checks.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| AiError.kt | core/ai | Defines AiError kinds and maps throwables | None |
| NetworkMonitor.kt | core/ai | Network connectivity check using ConnectivityManager | None |
| AiRetry.kt | core/ai | Implements withRetry and stream retry helpers | AiError.kt, NetworkMonitor.kt, AiModels.kt |
| AiModels.kt | core/ai | Shared 30-second request options configuration | None |
| AiErrorExt.kt | core/ui | UI extension mapping AiError to string resources | AiError.kt |

## HLD
```mermaid
flowchart TD
   ui[ui/screens] --> vm[ViewModel]
   vm --> data[data/sources]
   data --> retry[core/ai/withRetry]
   retry --> net[core/ai/NetworkMonitor]
   retry --> ext[Firebase AI Logic]
```

## LLD
```mermaid
classDiagram
   class NetworkMonitor {
      <<interface>>
      +isConnected() Boolean
   }
   class AndroidNetworkMonitor {
      +isConnected() Boolean
   }
   AndroidNetworkMonitor ..|> NetworkMonitor
```

## Data flow
User Event -> ViewModel -> withRetry & NetworkMonitor -> Firebase AI Logic -> StateFlow -> Screen

## Concepts learned
- AI: Categorizing remote LLM SDK exceptions into semantic error types like QuotaExceeded, Timeout, and Blocked.
- OOP: Abstracting network connectivity monitoring behind an interface for testability and offline interception.
- Android engineering: Applying exponential/jittered backoff retry policies and request timeouts to robustify API calls.

## Decisions and doubts
- Used AppContextHolder in MainActivity to provide context to AndroidNetworkMonitor without changing data source signatures. Not verified on physical device.

## Confirm in the app
1. Run `.\gradlew.bat testDebugUnitTest` to verify all 150 unit tests pass cleanly.
2. Run `.\gradlew.bat assembleDebug` to verify successful compilation.
