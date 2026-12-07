# Day 06 Step 2 Report

## What was built
- Implemented TopicCleaner, QuizRound game session state holder, HintSource and QuestionReports domain interfaces.
- Built FirebaseHintSource data provider using Firebase AI Logic and InMemoryQuestionReports repository.
- Created QuizUiState, QuizEvent, QuizViewModel, and QuizViewModelFactory following light MVI architecture.
- Developed all Stitch screens (Topic, Loading, Error, Question, Result won/lost, and Exit dialog) with navigation drawer integration.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| TopicCleaner.kt | quiz/domain | Cleans and normalizes user topics | None |
| QuizRound.kt | quiz/domain | State holder for active game round, score, and lifelines | Question.kt, PrizeLadder.kt, FiftyFifty.kt |
| HintSource.kt | quiz/domain | Interface for hint generation and anti-leak validation | Question.kt |
| QuestionReports.kt | quiz/domain | Interface for reporting incorrect quiz questions | Question.kt |
| FirebaseHintSource.kt | quiz/data | Generates hints via Firebase AI model using AiModels | AiModels.kt, HintSource.kt, Question.kt |
| InMemoryQuestionReports.kt | quiz/data | In-memory store for reported quiz questions | Question.kt, QuestionReports.kt |
| QuizUiState.kt | quiz/ui | Immutable UI state for the quiz feature | QuizRound.kt |
| QuizEvent.kt | quiz/ui | User action events for the quiz ViewModel | None |
| QuizViewModel.kt | quiz/ui | Manages game lifecycle, loading, state updates, and lifelines | TopicCleaner.kt, QuizRound.kt, HintSource.kt, QuestionReports.kt, QuizGame.kt, QuizGameResult.kt |
| QuizViewModelFactory.kt | quiz/ui | Manual factory wiring ViewModel dependencies | QuizViewModel.kt, QuizGame.kt, FirebaseQuizEngine.kt, FirebaseHintSource.kt, InMemoryQuestionReports.kt |
| QuizRoute.kt | quiz/ui | Screen entry point binding ViewModel state to QuizScreen | QuizViewModel.kt, QuizScreen.kt |
| QuizScreen.kt | quiz/ui | Stateless coordinator rendering phase-specific content | QuizUiState.kt, QuizEvent.kt, QuizErrorContent.kt, QuizExitDialog.kt, QuizLoadingContent.kt, QuizQuestionContent.kt, QuizResultContent.kt, QuizTopicContent.kt |
| QuizTopicContent.kt | quiz/ui/components | Topic selection screen with chips and text input | QuizEvent.kt, QuizUiState.kt |
| QuizLoadingContent.kt | quiz/ui/components | Loading indicator screen while generating questions | None |
| QuizErrorContent.kt | quiz/ui/components | Error screen with Retry and Change topic actions | None |
| QuizQuestionContent.kt | quiz/ui/components | Active question screen with prize ladder, options, and lifelines | PrizeLadder.kt, QuizEvent.kt, QuizUiState.kt |
| QuizResultContent.kt | quiz/ui/components | Win/loss result screen with report action and snackbar | QuizEvent.kt, QuizUiState.kt |
| QuizExitDialog.kt | quiz/ui/components | Confirmation dialog when exiting an active game | None |

## HLD
```mermaid
flowchart TD
   nav[navigation] --> ui[quiz/ui]
   ui --> vm[QuizViewModel]
   vm --> domain[quiz/domain]
   domain --> data[quiz/data]
   data --> ext[Firebase AI Logic]
```

## LLD
```mermaid
classDiagram
   class QuizViewModel {
      +onEvent(event)
      +uiState StateFlow
   }
   class QuizRound {
      +pickAnswer(index)
      +useFiftyFifty()
      +nextQuestion()
   }
   class QuizGame {
      +newGame(topic)
   }
   class FirebaseHintSource {
      +getHint(topic, question)
   }
   QuizViewModel --> QuizGame
   QuizViewModel --> QuizRound
   QuizViewModel --> FirebaseHintSource
```

## Data flow
QuizEvent -> QuizViewModel -> QuizRound / QuizGame -> StateFlow -> QuizScreen

## Concepts learned
- AI: Dynamic hint generation with anti-leak verification ensuring hints never quote the answer text.
- OOP: Pure domain state management in QuizRound handling game progression immutably.
- Android engineering: MVI pattern separation with stateless Compose screens and Route-owned ViewModels.

## Decisions and doubts
- Excluded the Share button from result screens per strict task instructions. Not verified on physical device.

## Confirm in the app
1. Launch app and open AI Crorepati from the navigation drawer.
2. Pick a topic (e.g. Space) and tap Start game.
3. Answer questions, use 50:50 and Hint lifelines, and observe the prize ladder climb.
