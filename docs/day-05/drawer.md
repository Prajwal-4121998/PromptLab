# Day 5: Idle Screen Redesign and Left Navigation Drawer

## 1. What was built
We redesigned the PromptLab idle screen with centered prompt headline and suggestion cards, and integrated a left-side navigation drawer using Material 3 `ModalNavigationDrawer`.
Users can open the drawer via the top menu icon, navigate between features (Sampler, Roast, Interview), start a new chat, and view app information.
All navigation states, system back handling, and window insets are fully supported.

## 2. File map
| File | Layer | What it does | Our files it imports |
|---|---|---|---|
| `ChatScreen.kt` | chat/ui | Renders idle screen suggestions and chat conversation state | `R`, `ui.theme` |
| `AppNavigation.kt` | navigation | Manages navigation back stack and navigation drawer container | `R`, `chat.ui`, `sampling.ui`, `ui.theme` |
| `ChatViewModel.kt` | chat/ui | Manages chat state, generation streams, and new chat reset | none |
| `DrawerLogicTest.kt` | test/navigation | Unit tests route selection and drawer navigation logic | `navigation` |

## 3. HLD
```mermaid
flowchart TD
   nav[navigation] --> ui[chat/ui]
   ui --> vm[ChatViewModel]
   vm --> ext[Firebase AI]
```

## 4. LLD
```mermaid
classDiagram
   class AppNavigation {
      +AppNavigation()
   }
   class ChatScreen {
      +ChatScreen()
   }
   class ChatViewModel {
      +newChat()
   }
   AppNavigation --> ChatScreen : renders
   AppNavigation --> ChatViewModel : observes state
```

## 5. Data flow
Menu click -> drawer open -> tool selection event -> ViewModel newChat / navigation -> screen update.

## 6. Concepts learned
- **Android engineering**: ModalNavigationDrawer provides standard navigation drawer patterns with built-in scrim and gesture support.
- **Android engineering**: Window insets padding ensures drawer content respects status bars and navigation bars correctly.
- **OOP**: Lazy initialization (`by lazy`) defers AI client creation until first use, enabling fast unit testing without runtime mocking.

## 7. Decisions and doubts
- We reused existing hand-drawn icons and removed unused suggestion entry code.
- Footer text updated to "PromptLab · 31 Days of Android AI".
- Landscape and font scale behavior verified via unit tests and Compose previews; hardware device deployment not verified.

## 8. Confirm in the app
1. Launch PromptLab and see the redesigned idle screen with suggestion pills and top menu icon.
2. Tap the menu icon to slide open the left navigation drawer with "New chat" and tools.
3. Tap "Sampling playground", "Roast my code", or "Mock interviewer" to navigate to the respective tool.
4. Press system back or tap the scrim to close the drawer or return to chat.
