import type { Note } from './note.js';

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

export type Change = NoteAdded | NoteRemoved;
