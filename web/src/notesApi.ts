import { NoteId, type BoardEvent, type Edit, type NewNote, type Position, type Versioned } from './note.js';

interface NoteJson {
  readonly id: string;
  readonly position: Versioned<Position>;
  readonly text: Versioned<string>;
}

type EventJson =
  | { readonly type: 'noteChanged'; readonly note: NoteJson }
  | { readonly type: 'noteRemoved'; readonly id: string };

function toEvent(json: EventJson): BoardEvent {
  return json.type === 'noteRemoved'
    ? { type: json.type, id: NoteId.valueOf(json.id) }
    : { type: json.type, note: { ...json.note, id: NoteId.valueOf(json.note.id) } };
}

export class NotesApi {
  private lastRequest: Promise<unknown> = Promise.resolve();

  public listen(listener: (event: BoardEvent) => void): () => void {
    const socket = new WebSocket(`${location.origin.replace(/^http/, 'ws')}/api/events`);
    const onMessage = (message: MessageEvent<string>): void => listener(toEvent(JSON.parse(message.data)));
    socket.addEventListener('message', onMessage);
    return () => {
      socket.removeEventListener('message', onMessage);
      socket.close();
    };
  }

  public async add(note: NewNote): Promise<void> {
    await this.sendInOrder('POST', '/api/notes', { ...note, id: note.id.toString() });
  }

  public async remove(id: NoteId): Promise<void> {
    await this.sendInOrder('DELETE', `/api/notes/${id}`);
  }

  public async move(id: NoteId, edit: Edit<Position>): Promise<void> {
    await this.sendInOrder('PUT', `/api/notes/${id}/position`, edit);
  }

  public async editText(id: NoteId, edit: Edit<string>): Promise<void> {
    await this.sendInOrder('PUT', `/api/notes/${id}/text`, edit);
  }

  private sendInOrder(method: string, url: string, body?: unknown): Promise<Response> {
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
