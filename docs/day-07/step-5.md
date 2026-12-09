# Day 07 Step 5 Report

## What was built
- Created shared `PromptLabTopBar` and `Debounce` helper in `core/ui`.
- Fixed extra top toolbar padding across all screens including Roast and Chat idle.
- Added debounce to all action buttons and clickables across screens.
- Redesigned Chat idle screen to precisely match Stitch HTML specification.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| PromptLabTopBar.kt | core/ui | Shared top app bar composable | R.kt, ArrowBackIcon |
| Debounce.kt | core/ui | Shared click debounce helper and modifier | None |
| ChatScreen.kt | chat/ui | Chat idle and result screen with Stitch design | PromptLabTopBarCustom.kt, Debounce.kt, Theme.kt |
| QuizTopicContent.kt | quiz/ui | Quiz topic input screen with shared top bar | PromptLabTopBar.kt, Debounce.kt, QuizEvent.kt |
| InterviewTopBar.kt | interview/ui | Interview header with shared top bar | PromptLabTopBar.kt, Debounce.kt |
| RoastComponents.kt | roast/ui | Roast top bar and buttons with debounce | PromptLabTopBar.kt, Debounce.kt |
| QuizViewModel.kt | quiz/ui | ViewModel handling raw topic typing and submit cleaning | TopicCleaner.kt, QuizUiState.kt |
| TopicCleanerTest.kt | test | Unit tests for topic cleaning, spacing, and capping | TopicCleaner.kt |

## HLD
```mermaid
flowchart TD
   ui[ui/components] --> topbar[core/ui/PromptLabTopBar]
   ui --> debounce[core/ui/Debounce]
   ui --> vm[ViewModel]
   vm --> domain[domain/TopicCleaner]
```

## LLD
```mermaid
classDiagram
   class PromptLabTopBar {
      +PromptLabTopBar()
   }
   class Debounce {
      +rememberDebouncedClick()
      +debouncedClickable()
   }
   class TopicCleaner {
      +clean()
      +isUsable()
   }
   class ChatScreen {
      +ChatScreen()
   }
   ChatScreen --> PromptLabTopBar
   ChatScreen --> Debounce
   TopicCleanerTest ..|> TopicCleaner
```

## Data flow
User tap/type -> Debounce check -> Event -> ViewModel -> State -> Screen render

## Concepts learned
- AI: Preserving model prompt formatting and user intent during chat idle interactions.
- OOP: Reusing common UI primitives and extension helpers across modular feature packages.
- Android engineering: Preventing double taps and window inset duplication across Scaffold and TopAppBar.

## Decisions and doubts
- Used 500ms debounce window for all action buttons. Not verified on physical device.

## Confirm in the app
1. Run `.\gradlew.bat :app:testDebugUnitTest` to verify 154 passing unit tests.
2. Open Chat idle screen and verify Stitch design alignment and spacing.
3. Type spaces in quiz topic field and confirm spaces are preserved while typing.
