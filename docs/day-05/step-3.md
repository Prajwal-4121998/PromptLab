# Step 3: Screens and navigation

## What was built
- Built stateless `InterviewScreen` rendering setup, chat, and scorecard stage components.
- Added `TokenMeter` displaying cumulative token count, cost estimation, and visual token bars.
- Integrated `InterviewRoute` with Navigation3 `AppNavigation` back stack.
- Created Compose preview previews covering setup, normal interview, loading, error, and scorecard states.

Feature boundary crossing imports: none

## File map
| file | layer | what it does | our files it imports |
| --- | --- | --- | --- |
| `InterviewScreen.kt` | ui | Container composable delegating UI rendering based on interview stage | InterviewChatScreen, ScorecardScreen, SetupScreen |
| `InterviewRoute.kt` | ui | Route composable obtaining ViewModel state and passing handlers | none |
| `InterviewScreenPreview.kt` | ui | Compose previews for setup, chat, loading, error, and scorecard screens | FinalResult, InterviewError, Memory, Scorecard, Usage, PromptLabTheme |
| `ChatComponents.kt` | ui | Composables for chat list, message bubbles, loading dots, error banner, and answer input box | InterviewError, ChatMessage, InterviewEvent, InterviewUiState, AccentGradient, ArrowUpIcon, ErrorIcon, TokenTextStyle |
| `InterviewTopBar.kt` | ui | Top bars and 5-step progress bar for the interview feature | TOTAL_QUESTIONS, Usage, AccentGradient, ArrowBackIcon, TokenTextStyle |
| `ScorecardComponents.kt` | ui | Scorecard UI components displaying full memory vs last 3 comparison cards | FinalResult, Memory, InterviewEvent, InterviewUiState, AccentGradient, AmberYellow, EmeraldGreen, IndigoAccent, TokenTextStyle |
| `SetupComponents.kt` | ui | Setup screen UI components for topic selection chip flow and level choices | InterviewOptions, InterviewEvent, InterviewUiState, AccentGradient, ArrowForwardIcon, CheckIcon, TokenTextStyle |
| `TokenMeter.kt` | ui | Component rendering token usage counts, USD cost, and animated usage bars | Usage, IndigoAccent, TokenTextStyle, VioletAccent |
| `InterviewEntry.kt` | navigation | Navigation entry wrapper hosting InterviewRoute | InterviewRoute |
| `AppNavigation.kt` | navigation | Central navigation composable managing serializable routes and back stack | ChatScreen, ChatViewModel, SamplerScreen, SamplerViewModel |

## HLD
```mermaid
flowchart TD
    nav[navigation] --> ui[interview/ui]
    ui --> vm[InterviewViewModel]
    vm --> domain[interview/domain]
```

## LLD
```mermaid
classDiagram
    class InterviewRoute {
        +InterviewRoute(onBack, viewModel)
    }
    class InterviewScreen {
        +InterviewScreen(state, onEvent, onBack)
    }
    class SetupScreen {
        +SetupScreen(state, onEvent, onBack)
    }
    class InterviewChatScreen {
        +InterviewChatScreen(state, onEvent, onBack)
    }
    class ScorecardScreen {
        +ScorecardScreen(state, onEvent, onBack)
    }
    InterviewRoute --> InterviewScreen
    InterviewScreen --> SetupScreen
    InterviewScreen --> InterviewChatScreen
    InterviewScreen --> ScorecardScreen
```

## Data flow
user interaction -> InterviewEvent -> ViewModel -> InterviewUiState -> InterviewScreen

## Concepts learned
### AI
- Visualizing token meters gives users real-time feedback on LLM consumption and costs.

### OOP
- Stateless composables receive UI state and emit lambdas for high testability.

### Android engineering
- Navigation3 NavDisplay decouples routes with type-safe serializable back stacks.
- LaunchedEffect list state auto-scroll maintains chat scroll position on new messages.

## Decisions and doubts
- Used custom TopBar and token meter instead of generic app bar for interview progress tracking.
- Navigation entry wrappers keep feature route composables isolated.

## Confirm in the app
1. Launch app, tap Interview entry from home screen.
2. Select Topic and Level in setup screen and click Start.
3. Answer 5 questions and verify auto-scroll, loading states, token meter, and dual-memory scorecards.
