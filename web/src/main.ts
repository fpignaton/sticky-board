import { BoardView } from './boardView.js';
import { NotesApi } from './notesApi.js';

void new BoardView(document.body, new NotesApi()).load();
