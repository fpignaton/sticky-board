import { test as base, expect } from '@playwright/test';
import { setTimeout as wait } from 'node:timers/promises';
import type { APIRequestContext, Browser } from '@playwright/test';
import { BoardWindow } from './BoardWindow';
import type { ShownNote } from './BoardWindow';

const WINDOW_SIZE = { width: 700, height: 600 };
const SHOWN_RESULT_MS = 2500;

interface BoardFixtures {
  readonly emptyBoard: void;
  readonly windows: BoardWindow[];
  readonly alice: BoardWindow;
  readonly bob: BoardWindow;
}

interface WindowOptions {
  readonly baseURL: string | undefined;
  readonly headless: boolean;
  readonly slot: number;
}

async function getNoteIds(request: APIRequestContext): Promise<string[]> {
  const response = await request.get('/api/notes');
  return (await response.json()).map((note: { id: string }) => note.id);
}

async function openWindow(browser: Browser, { baseURL, headless, slot }: WindowOptions): Promise<BoardWindow> {
  const context = await browser.newContext({ baseURL, viewport: WINDOW_SIZE });
  const page = await context.newPage();
  if (!headless) {
    const session = await context.newCDPSession(page);
    const { windowId } = await session.send('Browser.getWindowForTarget');
    const bounds = { left: slot * (WINDOW_SIZE.width + 20), top: 0, width: WINDOW_SIZE.width + 16, height: WINDOW_SIZE.height + 90 };
    await session.send('Browser.setWindowBounds', { windowId, bounds });
  }
  await page.goto('/');
  return new BoardWindow(page);
}

export const test = base.extend<BoardFixtures>({
  emptyBoard: async ({ request }, use) => {
    const ids = await getNoteIds(request);
    await Promise.all(ids.map(id => request.delete(`/api/notes/${id}`)));
    await use();
  },
  windows: async ({ browser, baseURL, headless, emptyBoard }, use) => {
    const windows = await Promise.all([0, 1].map(slot => openWindow(browser, { baseURL, headless, slot })));
    await use(windows);
    if (!headless) {
      await wait(SHOWN_RESULT_MS);
    }
    await Promise.all(windows.map(window => window.close()));
  },
  alice: async ({ windows }, use) => {
    await use(windows[0]);
  },
  bob: async ({ windows }, use) => {
    await use(windows[1]);
  },
});

export async function expectNotes(windows: BoardWindow[], notes: ShownNote[]): Promise<void> {
  const sortByText = (shown: ShownNote[]): ShownNote[] => shown.toSorted((a, b) => a.text.localeCompare(b.text));
  await Promise.all(
    windows.map(window => expect.poll(async () => sortByText(await window.getNotes())).toEqual(sortByText(notes))),
  );
}
