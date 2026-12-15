# Sticky Board

A Java server that stores sticky notes and a plain TypeScript page that shows them. See README.md for how to run it.

## Commands

- `./gradlew build`: compile the server and run its tests. It must pass before every commit.
- `npm run build` in `web`: type-check and compile the board.
- `npm run e2e` in `web`: play the scenarios in a browser against a real server.

## How we work

- Write the failing test first, then the code that makes it pass, then tidy up. One behavior per test, named as a sentence.
- Commit in small steps: a test with the code that satisfies it, or a refactoring on its own. Never both in one commit.
- Ask before every commit, and say what it will contain. A design answer is not a go-ahead to write code.
- Make the smallest change that satisfies the request. No abstraction, option or class "for later".

## How the code is shaped

- The `stickyboard` package is the domain. It knows nothing about HTTP, JSON or sockets. The `web` package translates between the two and holds no rules.
- A rule lives in one small class that can be tested without a server.
- Every domain type that travels has its own class in `web` (`NoteJson`, `PositionJson`). Never translate one and pass its sibling raw.
- One word per action in every layer. What the domain calls `move` and `editText` keeps those names in the HTTP handlers, the browser's API and the view's callbacks. The domain's word wins.
- Use value objects (`NoteId`, `Position`) instead of bare strings and numbers, in Java and in the browser.
- The two halves of a pair sit next to each other: `add`, then `remove`.
- Name a method for what it does (`reloadOnFailure`, not `save`). A class that draws is a `*View`.
- Never call a query only so that it throws. Ask the question the code needs answered.
- Keep classes small with one responsibility. When you see a smell in code you touch, name it and fix it.
- Records are immutable: a change returns a new value.
- The board in the browser uses no framework. A note is drawn by one `render` method, whoever caused the change.
