# Day 07 Notes

## What I Built

- Centralized AI error handling, retry policies, debounced touch targets, and Firebase App Check integration.

## What I Measured or Broke

- 4 failures. Before (Day 5): raw error text in chat. Now: no internet gives a clear message, auto retry and a Retry button; wrong model gives "Something went wrong. Please try again." with Retry and no auto retry; blocked prompt gives "The prompt was blocked by safety filters." with no retry; fast taps are debounced (500 ms) with loading guards.
- App Check is in monitoring mode, not enforced.

## Concepts Learned

- Error classification mapping raw SDK exceptions to domain-specific `AiError` and `AiErrorKind`.
- Exponential backoff with random jitter for resilient network call retries.
- On-device app attestation using Firebase App Check with Debug and Play Integrity providers.

## Bugs Hit and Fixes

- Duplicate backstack entries pushed on rapid clicks (fixed with route check in navigation).
- Double status-bar padding in Scaffold top bars (fixed with shared `PromptLabTopBar`).

## Known Gaps

- App Check is in monitoring mode, not enforced.
- Play Integrity provider is not registered on Google Play Console yet.
