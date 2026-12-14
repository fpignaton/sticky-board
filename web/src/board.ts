import type { Note } from './note.js';
import type { NotesApi } from './notesApi.js';
import { NoteView } from './noteView.js';

export class Board {
  private readonly views = new Map<string, NoteView>();

  public constructor(private readonly element: HTMLElement, private readonly api: NotesApi) {
    this.element.addEventListener('dblclick', event => this.createNoteAt(event));
  }

  public async load(): Promise<void> {
    const notes = await this.api.getNotes();
    this.views.forEach(view => view.element.remove());
    this.views.clear();
    notes.forEach(note => this.show(note));
  }

  private createNoteAt(event: MouseEvent): void {
    if (event.target !== this.element) {
      return;
    }
    const note = { id: crypto.randomUUID(), position: { x: event.offsetX, y: event.offsetY }, text: '' };
    this.show(note).focus();
    this.save(this.api.add(note));
  }

  private show(note: Note): NoteView {
    const view = new NoteView(note, {
      moved: position => this.save(this.api.setPosition(note.id, position)),
      textEdited: text => this.save(this.api.setText(note.id, text)),
      removed: () => this.remove(note.id, view),
    });
    this.views.set(note.id, view);
    this.element.append(view.element);
    return view;
  }

  private remove(id: string, view: NoteView): void {
    view.element.remove();
    this.views.delete(id);
    this.save(this.api.remove(id));
  }

  private save(request: Promise<void>): void {
    request.catch(() => this.load());
  }
}
