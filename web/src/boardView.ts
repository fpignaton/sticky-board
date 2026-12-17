import type { Change } from './change.js';
import { NoteId, type Note } from './note.js';
import type { NotesApi } from './notesApi.js';
import { NoteView } from './noteView.js';

export class BoardView {
  private readonly views = new Map<NoteId, NoteView>();

  public constructor(private readonly element: HTMLElement, private readonly api: NotesApi) {
    this.element.addEventListener('dblclick', event => this.createNoteAt(event));
    this.element.querySelector('.board-undo')!.addEventListener('click', () => this.reloadOnFailure(this.undo()));
  }

  public async load(): Promise<void> {
    const notes = await this.api.getNotes();
    this.views.forEach(view => view.element.remove());
    this.views.clear();
    notes.forEach(note => this.addView(note));
  }

  private createNoteAt(event: MouseEvent): void {
    if (event.target !== this.element) {
      return;
    }
    const note = { id: NoteId.valueOf(crypto.randomUUID()), position: { x: event.offsetX, y: event.offsetY }, text: '' };
    this.addView(note).focus();
    this.reloadOnFailure(this.api.add(note));
  }

  private addView(note: Note, index = this.views.size): NoteView {
    const view = new NoteView(note, {
      moved: position => this.reloadOnFailure(this.api.move(note.id, position)),
      textEdited: text => this.reloadOnFailure(this.api.editText(note.id, text)),
      removed: () => this.remove(note.id),
    });
    this.views.set(note.id, view);
    this.element.insertBefore(view.element, this.element.querySelectorAll('.note')[index] ?? null);
    return view;
  }

  private removeView(id: NoteId): void {
    this.views.get(id)?.element.remove();
    this.views.delete(id);
  }

  private remove(id: NoteId): void {
    this.removeView(id);
    this.reloadOnFailure(this.api.remove(id));
  }

  private async undo(): Promise<void> {
    const change = await this.api.undo();
    if (change) {
      this.apply(change);
    }
  }

  private apply(change: Change): void {
    switch (change.type) {
      case 'noteAdded':
        this.addView(change.note, change.index);
        break;
      case 'noteRemoved':
        this.removeView(change.note.id);
        break;
      case 'noteMoved':
        this.views.get(change.id)?.move(change.to);
        break;
      case 'noteTextEdited':
        this.views.get(change.id)?.editText(change.to);
        break;
    }
  }

  private reloadOnFailure(request: Promise<void>): void {
    request.catch(() => this.load());
  }
}
