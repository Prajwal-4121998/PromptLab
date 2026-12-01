# PromptLab

A small Android app built for #31DaysOfAndroidAI.
Type a prompt, see the token count, then see Gemini's reply.

## Day 1: tokens and first call

- Kotlin, Jetpack Compose, Material 3
- Firebase AI Logic with the Gemini Developer API
- `ChatViewModel` with `StateFlow`
- Token count shown before the reply
- UI state with a data class and a sealed `ChatResult` (Idle, Loading, Success, Error)
- No API key in the app

## What I learned

- Models read tokens, not words.
- Same sentence: 11 tokens in English, 14 in Hindi.
- Model names expire, so they belong in Remote Config.
- A sealed result type removes impossible UI states.

## Run it yourself

1. Create a Firebase project and register the app with package `com.example.promptlab`.
2. Turn on **Firebase AI Logic** with the Gemini Developer API.
3. Download `google-services.json` and put it in `app/`.
4. Build and run.

`google-services.json` is not included in this repo.

## Structure

    app/src/main/java/com/example/promptlab/
    ├── MainActivity.kt
    └── ui/
        ├── chat/   (ChatUiState, ChatViewModel, ChatScreen)
        └── theme/  (colors, type, icons)
