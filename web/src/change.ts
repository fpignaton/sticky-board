import type { Note, NoteId, Position } from './note.js';

export interface NoteAdded {
  readonly type: 'noteAdded';
  readonly note: Note;
  readonly index: number;
}

export interface NoteRemoved {
  readonly type: 'noteRemoved';
  readonly note: Note;
  readonly index: number;
}

export interface NoteMoved {
  readonly type: 'noteMoved';
  readonly id: NoteId;
  readonly from: Position;
  readonly to: Position;
}

export interface NoteTextEdited {
  readonly type: 'noteTextEdited';
  readonly id: NoteId;
  readonly from: string;
  readonly to: string;
}

export type Change = NoteAdded | NoteRemoved | NoteMoved | NoteTextEdited;
