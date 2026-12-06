# Chat-style screen rules
For screens with a message list and an input box only.

## Send flow
- On Send: the user bubble appears at once, the input clears at once, a typing indicator shows below it, and Send is disabled.
- On success: the reply replaces the typing indicator.
- On failure: remove the user bubble, put the text back in the input, show the error and Retry.
- A second Send or Retry while loading does nothing.

## Input box
- Placeholder and typed text share the same start padding, font and baseline. Both are vertically centered with Send.
- Grows up to 4 lines, then scrolls. Sentence capitalization. Enter makes a new line.
- Read-only while loading, not disabled, so the keyboard stays.

## Message list
- Scrolls to the newest item when a message or the typing indicator is added, and when the keyboard opens.
- The typing indicator is a list item. Items have stable keys.
- Rotation keeps the draft and the scroll position.