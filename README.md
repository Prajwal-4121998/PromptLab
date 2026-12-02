# PromptLab

A small Android app built for #31DaysOfAndroidAI. Type a prompt, see the token count, then watch Gemini's reply stream in with live speed numbers.

Kotlin, Jetpack Compose, Material 3, Firebase AI Logic (Gemini Developer API). No API key in the app.

## Day 1: tokens and first call

What I built
- ChatViewModel with StateFlow
- Token count shown before the reply
- UI state: a data class for always-present fields, a sealed ChatResult (Idle, Loading, Success, Error) for exclusive states

What I learned
- Models read tokens, not words. Tokens are cost.
- Same sentence: 11 tokens in English, 14 in Hindi.
- Firebase AI Logic keeps the API key out of the APK.
- Model names expire, so they belong in Remote Config.
- A sealed result type removes impossible UI states.
- Composables stay stateless. Only the Activity talks to the ViewModel.

## Day 2: streaming

What I built
- generateContentStream(), so the reply appears word by word
- TTFT (time to first token) and total time, measured with TimeSource.Monotonic
- A Stop button that keeps the partial reply
- Token count runs in parallel, so it does not delay the first word
- Start screen with suggestion chips (one tap sends the prompt)

What I learned
- Users judge an AI feature by how fast the first word appears.
- TTFT stayed about the same for short and long answers (about 2.4 s vs 2.6 s).
- Total time grew with answer length (about 2.5 s vs 4.6 s). So streaming helps long answers the most.
- I guessed the wait was "thinking" time. Thinking tokens were 0. The data proved me wrong.
- The first call after launch was slow (7 to 10 s). Later calls took 2 to 3 s. Cause not confirmed.
- Always rethrow CancellationException, so Stop works.

Results (real phone, 2 runs each, small sample)

| Prompt | TTFT | Total | Reply tokens |
|---|---|---|---|
| One line | 2.7 s / 2.2 s | 2.8 s / 2.2 s | 36 / 26 |
| 300-word story | 3.1 s / 2.2 s | 5.2 s / 4.1 s | 403 / 412 |

## Run it

1. Create a Firebase project and register package `com.example.promptlab`.
2. Turn on Firebase AI Logic with the Gemini Developer API.
3. Put `google-services.json` in `app/` (not in this repo).
4. Build and run.

## Structure

```
com.example.promptlab/
├── MainActivity.kt
└── ui/
    ├── chat/   (ChatUiState, ChatViewModel, ChatScreen)
    └── theme/  (colors, type, icons)
```
