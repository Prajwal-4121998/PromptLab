# Day 06 Step 3 Report

## What was built
- Added weakest topic extraction to Interview prompt and ScorecardParser.
- Added WeakestTopicCard to Interview Scorecard with CTA linking to AI Crorepati.
- Wired one-time side effect navigation from Interview to Quiz pushing onto navigation back stack.
- Configured Quiz topic screen with interview prefilled banner, live counter, and source logging.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| Scorecard.kt | interview/domain | Scorecard model and loose parser for weakest topic | None |
| InterviewPrompt.kt | interview/domain | Generates prompt enforcing Weakest topic formatting | None |
| InterviewEvent.kt | interview/ui | User event and side-effect contracts for interview | None |
| InterviewViewModel.kt | interview/ui | Handles interview flow and emits quiz navigation side-effect | Scorecard.kt, ScorecardParser.kt, InterviewSession.kt, InterviewUiState.kt, InterviewEvent.kt |
| InterviewRoute.kt | interview/ui | Listens to view model side effects and hosts InterviewScreen | InterviewViewModel.kt, InterviewScreen.kt |
| ScorecardComponents.kt | interview/ui/components | Renders scorecard with new WeakestTopicCard | Scorecard.kt, InterviewUiState.kt, InterviewEvent.kt |
| QuizUiState.kt | quiz/ui | UI state holding prefilled interview topic flag | QuizRound.kt, TopicCleaner.kt |
| QuizViewModel.kt | quiz/ui | Manages quiz state, topic source tracking, and game start | QuizUiState.kt, QuizEvent.kt, QuizRound.kt, QuizGame.kt, TopicCleaner.kt |
| QuizViewModelFactory.kt | quiz/ui | Factory instantiating QuizViewModel with optional topic | QuizViewModel.kt, QuizGame.kt, FirebaseQuizEngine.kt, FirebaseHintSource.kt |
| QuizRoute.kt | quiz/ui | Routes initial topic to factory-backed QuizViewModel | QuizViewModel.kt, QuizScreen.kt |
| QuizTopicContent.kt | quiz/ui/components | Renders topic screen with interview banner and text field | QuizUiState.kt, QuizEvent.kt |
| AppRoute.kt | navigation | Sealed navigation routes with parameterized Quiz route | None |
| AppNavigation.kt | navigation | Coordinates drawer selection and back stack pushes | AppRoute.kt, InterviewRoute.kt, QuizRoute.kt, ChatViewModel.kt |
| InterviewEntry.kt | navigation | Entry wrapper wiring interview route to navigation | InterviewRoute.kt |

## HLD
```mermaid
flowchart TD
   nav[navigation] --> interview[interview/ui]
   nav --> quiz[quiz/ui]
   interview --> vmInt[InterviewViewModel]
   quiz --> vmQuiz[QuizViewModel]
   vmInt --> domainInt[interview/domain]
   vmQuiz --> domainQuiz[quiz/domain]
```

## LLD
```mermaid
classDiagram
   class InterviewViewModel {
      +onEvent(event)
      +effect SharedFlow~InterviewEffect~
   }
   class QuizViewModel {
      +onEvent(event)
      +uiState StateFlow~QuizUiState~
   }
   class ScorecardParser {
      +parse(text) Scorecard?
   }
   class TopicCleaner {
      +clean(raw) String
   }
   InterviewViewModel --> ScorecardParser
   QuizViewModel --> TopicCleaner
```

## Data flow
Scorecard event -> InterviewViewModel -> NavigateToQuiz effect -> Navigation backStack.add -> QuizViewModel -> QuizScreen

## Concepts learned
- AI: Extracting secondary structured metadata (weakest topic) alongside evaluation scores in LLM replies.
- OOP: Decoupling feature routes with one-time side-effect flows without cross-feature module dependencies.
- Android engineering: Preserving feature back stack state by pushing parameterized routes onto NavBackStack.

## Decisions and doubts
- Used `currentRoute is AppRoute.Quiz` for drawer selection so AI Crorepati stays highlighted with arguments. Not verified on physical device.

## Confirm in the app
1. Complete a mock interview to reach the Scorecard screen.
2. Tap "Quiz me on this topic" under the Weakest topic card.
3. Verify AI Crorepati opens with "From your interview. You can edit this." banner prefilled with the topic.
