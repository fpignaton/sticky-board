import { test as base } from '@playwright/test';
import type { APIRequestContext } from '@playwright/test';
import { BoardWindow } from './BoardWindow';

async function removeAllNotes(request: APIRequestContext): Promise<void> {
  const response = await request.get('/api/notes');
  const ids = (await response.json()).map((note: { id: string }) => note.id);
  await Promise.all(ids.map((id: string) => request.delete(`/api/notes/${id}`)));
}

export const test = base.extend<{ board: BoardWindow }>({
  board: async ({ page, request }, use) => {
    await removeAllNotes(request);
    await page.goto('/', { waitUntil: 'networkidle' });
    await use(new BoardWindow(page));
  },
});
