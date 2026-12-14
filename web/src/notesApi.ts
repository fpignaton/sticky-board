import type { Note, Position } from './note.js';

export class NotesApi {
  private lastRequest: Promise<unknown> = Promise.resolve();

  public async getNotes(): Promise<Note[]> {
    const response = await this.send('GET', '/api/notes');
    return response.json();
  }

  public async add(note: Note): Promise<void> {
    await this.send('POST', '/api/notes', note);
  }

  public async setPosition(id: string, position: Position): Promise<void> {
    await this.send('PUT', `/api/notes/${id}/position`, position);
  }

  public async setText(id: string, text: string): Promise<void> {
    await this.send('PUT', `/api/notes/${id}/text`, { text });
  }

  public async remove(id: string): Promise<void> {
    await this.send('DELETE', `/api/notes/${id}`);
  }

  private send(method: string, url: string, body?: unknown): Promise<Response> {
    const response = this.lastRequest.then(() => this.request(method, url, body));
    this.lastRequest = response.catch(() => undefined);
    return response;
  }

  private async request(method: string, url: string, body?: unknown): Promise<Response> {
    const response = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    if (!response.ok) {
      throw new Error(`${method} ${url} failed with status ${response.status}`);
    }
    return response;
  }
}
