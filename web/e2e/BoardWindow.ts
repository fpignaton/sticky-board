import type { Page, Response } from '@playwright/test';

export interface Point {
  readonly x: number;
  readonly y: number;
}

export interface ShownNote extends Point {
  readonly text: string;
}

const GRAB_OFFSET = { x: 20, y: 10 };

export class BoardWindow {
  public constructor(private readonly page: Page) {}

  public async addNote(position: Point): Promise<void> {
    const answer = this.waitForAnswer('/api/notes');
    await this.page.mouse.dblclick(position.x, position.y);
    await answer;
  }

  public async removeNote(index: number): Promise<void> {
    const answer = this.waitForAnswer('/api/notes/');
    await this.page.locator('.note-remove').nth(index).click();
    await answer;
  }

  public async moveNote(to: Point): Promise<void> {
    const [note] = await this.getNotes();
    await this.page.mouse.move(note.x + GRAB_OFFSET.x, note.y + GRAB_OFFSET.y);
    await this.page.mouse.down();
    await this.page.mouse.move(to.x + GRAB_OFFSET.x, to.y + GRAB_OFFSET.y, { steps: 10 });
    const answer = this.waitForAnswer('/position');
    await this.page.mouse.up();
    await answer;
  }

  public async editText(text: string): Promise<void> {
    const textArea = this.page.locator('.note-text');
    const answer = this.waitForAnswer('/text');
    await textArea.fill(text);
    await textArea.blur();
    await answer;
  }

  public async undo(): Promise<void> {
    const answer = this.waitForAnswer('/api/undo');
    await this.page.getByRole('button', { name: 'Undo' }).click();
    await answer;
  }

  public async reload(): Promise<void> {
    await this.page.reload({ waitUntil: 'networkidle' });
  }

  public getNotes(): Promise<ShownNote[]> {
    return this.page.locator('.note').evaluateAll((notes: HTMLElement[]) =>
      notes.map(note => ({
        x: parseFloat(note.style.left),
        y: parseFloat(note.style.top),
        text: note.getElementsByTagName('textarea')[0].value,
      })),
    );
  }

  private waitForAnswer(urlPart: string): Promise<Response> {
    return this.page.waitForResponse(
      response => response.url().includes(urlPart) && response.request().method() !== 'GET',
    );
  }
}
