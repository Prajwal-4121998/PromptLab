# PromptLab — agent rules

## Project
- Package: com.example.promptlab. Kotlin, Jetpack Compose, Material 3, Firebase AI Logic (firebase-ai), version catalog, minSdk 24.
- Navigation 3, lifecycle 2.11.0, kotlinx-serialization, kotlinx-coroutines.
- Windows. Use PowerShell commands, for example `.\gradlew.bat testDebugUnitTest`.

## Architecture
- Light MVI, feature-first. One UiState, one Event, one onEvent() per screen. Screens are stateless.
- domain/ is pure Kotlin: no Android, no Firebase.
- Firebase types only in data/.
- A feature never imports another feature. Only navigation/ knows all.
- ViewModel talks to an interface, so tests use a fake.
- Use MaterialTheme and the shared theme. No duplicate design tokens.

## Compose UI
- Screens take UiState and an onEvent lambda. No ViewModel inside a screen composable.
- The route composable gets the ViewModel and collects state with collectAsStateWithLifecycle().
- Colors, type and shapes come from MaterialTheme. Never add a second token file. If a Stitch value is missing from the theme, use the closest theme value and tell me.
- Every user-facing string goes in strings.xml.
- Every screen gets @Preview functions with sample state.
- LazyColumn items use stable keys.

## Screen quality (new or changed screens only)
- Handle status bar, navigation bar, cutout and keyboard insets the same way as roast/ui. Input fields use imePadding.
- Design loading, error with Retry, empty and long-text states, with previews.
- Check portrait, landscape, small phone, 200% font scale, dark and light.
- 48dp touch targets, contentDescription on icons, readable contrast.
- A second tap on Send or Retry while loading does nothing.
- Chat-style screens (message list and input box): also follow docs/day-05/ui-chat-rules.md.
- Do not edit other features unless the task says so.

## Do not
- Do not add dependencies unless the task says so.
- Do not add Hilt, use cases or mappers yet.
- Do not add material-icons-extended. Icons are hand-drawn ImageVectors.
- Do not guess names. Read an existing file before touching it. Never rewrite it from memory.
- Do not create files the task does not list. The step report is always allowed.
- Always rethrow CancellationException.
- Do not predict results. Report only what you saw.

## Step report (required at the end of every task)
Write `docs/day-NN/step-N.md` (NN = challenge day, N = step number).
Sections, in this order. Max about 60 lines. Simple words, short sentences.
1. What was built: 3 to 5 lines.
2. File map: table with columns file | layer | what it does | our files it imports. Build it from the real import statements, never from the task text.
3. HLD: one Mermaid flowchart TD of the layers (navigation, ui, viewmodel, domain, data, external).
4. LLD: one Mermaid classDiagram of the classes touched in this step. Use --> for uses and ..|> for implements.
5. Data flow: one line, for example event -> ViewModel -> state -> screen.
6. Concepts learned: AI, OOP, Android engineering. Max 3 bullets each. Only concepts used in this step. One simple sentence each, with why it matters.
7. Decisions and doubts: what you chose that the task did not say. Write "not verified" for anything you did not check.
8. Confirm in the app: numbered steps with what I should see.
   Do not copy code into the doc.

Chat reply, max 10 lines: files created, changed, deleted. Test counts copied from Gradle. Path of the step doc.

Example HLD shape:
```mermaid
flowchart TD
   nav[navigation] --> ui[interview/ui]
   ui --> vm[InterviewViewModel]
   vm --> domain[interview/domain]
   domain --> data[interview/data]
   data --> ext[Gemini]
```