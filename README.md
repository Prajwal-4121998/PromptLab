# PromptLab

A small Android app built for #31DaysOfAndroidAI. Type a prompt, see the token count, then watch Gemini's reply stream in with live speed numbers.

## What it does

- Day 1: tokens and first call
- Day 2: streaming, TTFT and total time, Stop button, new idle screen

Features:

- Reply streams in word by word with `generateContentStream()`
- Token count of your prompt
- TTFT (time to first token) and total time for every reply
- Stop button that keeps the partial reply
- Suggestion chips on the start screen. One tap sends the prompt.

## Screenshots

| Idle | Streaming | Done |
|---|---|---|
| ![Idle](.screenshots/idle.png) | ![Streaming](.screenshots/streaming.png) | ![Done](.screenshots/done.png) |

## Stack

- Kotlin, Jetpack Compose, Material 3
- Firebase AI Logic with the Gemini Developer API
- ChatViewModel with StateFlow
- UI state with a data class and a sealed ChatResult (Idle, Loading, Success, Error)
- Hand-drawn vector icons (no material-icons-extended)
- No API key in the app

## Day 2 results

Measured on a real phone. 2 runs per prompt, so a small sample. Treat it as a rough guide.

| Prompt | TTFT | Total | Stream time | Reply tokens |
|---|---|---|---|---|
| One line (run 1) | 2.7 s | 2.8 s | 53 ms | 36 |
| One line (run 2) | 2.2 s | 2.2 s | 98 ms | 26 |
| 300-word story (run 1) | 3.1 s | 5.2 s | 2.1 s | 403 |
| 300-word story (run 2) | 2.2 s | 4.1 s | 1.9 s | 412 |

Stream time = total time minus TTFT.

## What I learned

Day 1:

- Models read tokens, not words.
- Same sentence: 11 tokens in English, 14 in Hindi.
- Model names expire, so they belong in Remote Config.
- A sealed result type removes impossible UI states.

Day 2:

- TTFT stayed about the same for short and long answers (about 2.4 s vs 2.6 s).
- Total time grew with the answer length (about 2.5 s vs 4.6 s).
- So streaming helps long answers the most. Short answers arrive almost in one piece.
- I guessed the wait was "thinking" time. Thinking tokens were 0, so I was wrong.
- The first call after launch was slow (7 to 10 s). Later calls took 2 to 3 s. I have not confirmed the cause.
- Count tokens in parallel with the stream, so it does not delay the first word.
- Always rethrow CancellationException, so Stop works.

## Run it yourself

1. Create a Firebase project and register the app with package `com.example.promptlab`.
2. Turn on Firebase AI Logic with the Gemini Developer API.
3. Download `google-services.json` and put it in `app/`.
4. Build and run.

`google-services.json` is not included in this repo.

To see the timing numbers, run this in PowerShell while you use the app:

```powershell
adb logcat -s PromptLab:D
```

Each reply prints one line with TTFT, total time, stream time, length and token counts.

## Structure

```
app/src/main/java/com/example/promptlab/
├── MainActivity.kt
└── ui/
    ├── chat/
    │   ├── ChatUiState.kt    (data class + sealed ChatResult)
    │   ├── ChatViewModel.kt  (streaming, timing, cancel)
    │   └── ChatScreen.kt     (stateless composables)
    └── theme/                (colors, type, icons)
```

## Known issues and next steps

- Replies show raw markdown (`**`). Needs a markdown renderer.
- Model name is hard-coded. Move it to Remote Config.
- App Check is Unenforced while building. Switch to the debug provider and enforce it.
- Add a repository layer, a single sealed UI state and unit tests.
- The free-tier quota can block heavy testing.
