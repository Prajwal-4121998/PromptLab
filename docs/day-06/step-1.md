# Day 06 Step 1 Report

## What was built
- Created the domain core for AI Crorepati quiz: Question model, QuestionRules validator, shuffle, FiftyFifty lifeline helper, and 10-level PrizeLadder.
- Defined the QuizEngine interface and QuizGame game-session coordinator with fallback attempt logic.
- Built FirebaseQuizEngine with JSON schema generation config and QuizParser using kotlinx-serialization.
- Wrote thorough unit test suites covering validity rules, shuffle preservation, lifelines, parser error handling, and game retry logic.

## File map
| File | Layer | What it does | Our files it imports |
| --- | --- | --- | --- |
| Question.kt | quiz/domain | Immutable question model and option shuffle logic | None |
| QuestionRules.kt | quiz/domain | Validates question options, answer, explanation, and difficulty | Question.kt |
| FiftyFifty.kt | quiz/domain | Selects two wrong option indexes for the 50:50 lifeline | Question.kt |
| PrizeLadder.kt | quiz/domain | Defines 10 prize amounts from ₹1,000 to ₹1 crore | None |
| QuizEngine.kt | quiz/domain | Interface for question generation engines and raw result type | Question.kt |
| QuizGame.kt | quiz/domain | Manages quiz generation attempts, filtering, shuffling, and stats | Question.kt, QuestionRules.kt, QuizEngine.kt |
| QuizParser.kt | quiz/data | Parses Gemini JSON into Question objects skipping broken items | Question.kt |
| FirebaseQuizEngine.kt | quiz/data | Calls Firebase AI Logic model with JSON schema and logs statistics | AiModels.kt, QuestionRules.kt, QuizEngine.kt, QuizParser.kt |

## HLD
```mermaid
flowchart TD
   game[QuizGame] --> domain[quiz/domain]
   domain --> data[FirebaseQuizEngine]
   data --> parser[QuizParser]
   data --> ext[Firebase AI Logic]
```

## LLD
```mermaid
classDiagram
   class QuizEngine {
      <<interface>>
      +fetchQuestions(topic, attempt) QuizRawResult
   }
   class FirebaseQuizEngine {
      +fetchQuestions(topic, attempt) QuizRawResult
   }
   class QuizGame {
      +newGame(topic, random) QuizGameResult
   }
   class QuestionRules {
      +isValid(question) Boolean
   }
   class QuizParser {
      +parse(text) List~Question~
   }
   FirebaseQuizEngine ..|> QuizEngine
   QuizGame --> QuizEngine
   QuizGame --> QuestionRules
   FirebaseQuizEngine --> QuizParser
```

## Data flow
QuizGame -> QuizEngine.fetchQuestions -> Firebase AI Logic -> QuizParser -> QuestionRules -> QuizBatch

## Concepts learned
- AI: Enforcing structured JSON responses from LLM models using OpenAPI Schema definitions in Firebase AI Logic.
- OOP: Decoupling domain logic (QuizGame, QuestionRules) from external API contracts using interfaces (QuizEngine).
- Android engineering: Tolerant JSON parsing with kotlinx-serialization to prevent single item corruption from failing batch processing.

## Decisions and doubts
- Created `core/ai/AiModels.kt` for `GEMINI_LITE_MODEL` ("gemini-3.5-flash-lite"); interview/, roast/, and chat/ move to core/ai in Day 7.
- Structured Logcat tag PromptLab output to report attempt count, received count, valid count, and answer position distribution. Not verified on physical device.

## Confirm in the app
1. Run `.\gradlew.bat testDebugUnitTest` to verify all 108 unit tests pass cleanly.
2. Run `.\gradlew.bat assembleDebug` to confirm the app compiles without build errors.
