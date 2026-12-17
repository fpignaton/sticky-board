import type { Change } from './change.js';
import { NoteId, type Note, type Position } from './note.js';

interface NoteJson {
  readonly id: string;
  readonly position: Position;
  readonly text: string;
}

interface NoteAddedJson {
  readonly type: 'noteAdded';
  readonly note: NoteJson;
  readonly index: number;
}

interface NoteRemovedJson {
  readonly type: 'noteRemoved';
  readonly note: NoteJson;
  readonly index: number;
}

interface NoteMovedJson {
  readonly type: 'noteMoved';
  readonly id: string;
  readonly from: Position;
  readonly to: Position;
}

interface NoteTextEditedJson {
  readonly type: 'noteTextEdited';
  readonly id: string;
  readonly from: string;
  readonly to: string;
}

type ChangeJson = NoteAddedJson | NoteRemovedJson | NoteMovedJson | NoteTextEditedJson;

function toNote(json: NoteJson): Note {
  return { ...json, id: NoteId.valueOf(json.id) };
}

function toJson(note: Note): NoteJson {
  return { ...note, id: note.id.toString() };
}

function toChange(json: ChangeJson): Change {
  switch (json.type) {
    case 'noteAdded':
    case 'noteRemoved':
      return { ...json, note: toNote(json.note) };
    case 'noteMoved':
    case 'noteTextEdited':
      return { ...json, id: NoteId.valueOf(json.id) };
  }
}

export class NotesApi {
  private lastRequest: Promise<unknown> = Promise.resolve();

  public async getNotes(): Promise<Note[]> {
    const response = await this.sendInOrder('GET', '/api/notes');
    return (await response.json() as NoteJson[]).map(toNote);
  }

  public async add(note: Note): Promise<void> {
    await this.sendInOrder('POST', '/api/notes', toJson(note));
  }

  public async move(id: NoteId, position: Position): Promise<void> {
    await this.sendInOrder('PUT', `/api/notes/${id}/position`, position);
  }

  public async editText(id: NoteId, text: string): Promise<void> {
    await this.sendInOrder('PUT', `/api/notes/${id}/text`, { text });
  }

  public async remove(id: NoteId): Promise<void> {
    await this.sendInOrder('DELETE', `/api/notes/${id}`);
  }

  public async undo(): Promise<Change | undefined> {
    const response = await this.sendInOrder('POST', '/api/undo');
    return response.status === 204 ? undefined : toChange(await response.json() as ChangeJson);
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
