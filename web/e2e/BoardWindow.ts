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
  private readonly refusedRequests: string[] = [];

  public constructor(private readonly page: Page) {
    page.on('response', response => {
      if (!response.ok()) {
        this.refusedRequests.push(`${response.request().method()} ${response.status()}`);
      }
    });
  }

  public static async removeNoteAtOnce(windows: BoardWindow[]): Promise<void> {
    const buttons = await Promise.all(
      windows.map(window => window.page.locator('.note-remove').evaluateHandle((button: HTMLElement) => button)),
    );
    await Promise.all(
      windows.flatMap((window, index) => [
        window.waitForAnswer('/api/notes/'),
        buttons[index].evaluate(button => button.click()),
      ]),
    );
  }

  public async addNote(position: Point, text: string): Promise<void> {
    await this.page.mouse.dblclick(position.x, position.y);
    await this.page.locator('.note-text:focus').fill(text);
    await this.leaveNote();
  }

  public async grabNote(): Promise<void> {
    const [note] = await this.getNotes();
    await this.page.mouse.move(note.x + GRAB_OFFSET.x, note.y + GRAB_OFFSET.y);
    await this.page.mouse.down();
  }

  public async dragNoteTo(position: Point): Promise<void> {
    await this.page.mouse.move(position.x + GRAB_OFFSET.x, position.y + GRAB_OFFSET.y, { steps: 30 });
  }

  public async dropNote(): Promise<void> {
    await Promise.all([this.waitForAnswer('/position'), this.page.mouse.up()]);
  }

  public async typeInNote(text: string): Promise<void> {
    await this.page.locator('.note-text').fill(text);
  }

  public async leaveNote(): Promise<void> {
    await Promise.all([this.waitForAnswer('/text'), this.page.locator('.note-text:focus').blur()]);
  }

  public async removeNote(): Promise<void> {
    await this.page.locator('.note-remove').click();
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

  public async close(): Promise<void> {
    await this.page.context().close();
  }

  public getRefusedRequests(): string[] {
    return this.refusedRequests;
  }

  private waitForAnswer(urlPart: string): Promise<Response> {
    return this.page.waitForResponse(
      response => response.url().includes(urlPart) && response.request().method() !== 'GET',
    );
  }
}
