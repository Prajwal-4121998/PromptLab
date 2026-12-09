# Day 06 Notes

## What I Built

- AI Crorepati quiz, 10 questions, topic chips plus custom topic, lifelines 50:50 and Ask the AI.

## What I Measured or Broke

- 5 games, 3 topics (Cricket, Bollywood, Jetpack Compose), 60 questions, all 12 of 12 received were valid, 0 failed my checks.
- Correct answer position before shuffle: A 16, B 28, C 15, D 1.
- Wrong facts: 0 (small sample, topics I know well).

## Concepts Learned

- JSON schema enforcement using Gemini `responseSchema` for type-safe structured output generation.
- Position shuffling of multiple-choice options to fix model bias toward specific answer indices.
- Fail-fast topic and format validation rules (`QuestionRules`) to discard invalid model output.

## Bugs Hit and Fixes

- Unbalanced correct answer index distribution from model outputs (fixed by client-side option shuffling).
- Special characters and whitespace handling in topic input (fixed with `TopicCleaner`).

## Known Gaps

- Correct answer position before shuffle leans heavily towards B (28) and A (16) while D is rare (1).
- Fact verification performed on a small manual sample.
