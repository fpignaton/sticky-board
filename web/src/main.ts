import { BoardView } from './boardView.js';
import { NotesApi } from './notesApi.js';

new BoardView(document.body, new NotesApi()).load();
