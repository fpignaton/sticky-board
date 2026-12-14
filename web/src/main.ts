import { Board } from './board.js';
import { NotesApi } from './notesApi.js';

void new Board(document.body, new NotesApi()).load();
