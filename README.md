# Sticky Board

A small board of sticky notes: a Java server that stores the notes and a plain TypeScript page that shows them.

Built for the closing lecture of *Software Development Methods 2026* at the University of Trieste.

## Run it

You need Java 21 and Node 22.

```
cd web
npm install
npm run build
cd ..
./gradlew run
```

Then open http://localhost:7070.

- Double-click the board to add a note.
- Drag a note by its top bar.
- Type in a note; the text is saved when you leave it.
- The × removes it.

Notes live in memory, so they are gone when the server stops.

## Work on it

- `./gradlew build` compiles the server and runs its tests.
- `npm run watch` in `web` recompiles the board on every change. Restart the server to see it: the page is packaged with the server.
- `npm run e2e` in `web` starts the server and plays the collaboration scenarios in two browser windows. The first time, run `npx playwright install chromium`.
- `npm run e2e:show` does the same with the windows visible. Set `SLOW_MO=300` to slow it down enough to follow.

## Layout

- `src/main/java/it/esteco/stickyboard`: the board and its notes, with no knowledge of the web.
- `src/main/java/it/esteco/stickyboard/web`: the HTTP API and the server.
- `web/src`: the board in the browser.
- `web/e2e`: scenarios with two people on the same board.
