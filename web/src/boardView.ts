import { NoteId, type BoardEvent, type Note } from './note.js';
import type { NotesApi } from './notesApi.js';
import { NoteView } from './noteView.js';

export class BoardView {
  private readonly views = new Map<NoteId, NoteView>();
  private stopListening: () => void = () => undefined;

  public constructor(private readonly element: HTMLElement, private readonly api: NotesApi) {
    this.element.addEventListener('dblclick', event => this.createNoteAt(event));
  }

  public load(): void {
    this.stopListening();
    this.views.forEach(view => view.element.remove());
    this.views.clear();
    this.stopListening = this.api.listen(event => this.apply(event));
  }

  private apply(event: BoardEvent): void {
    if (event.type === 'noteRemoved') {
      this.hide(event.id);
    } else {
      this.showOrRender(event.note);
    }
  }

  private createNoteAt(event: MouseEvent): void {
    if (event.target !== this.element) {
      return;
    }
    const id = NoteId.valueOf(crypto.randomUUID());
    const position = { x: event.offsetX, y: event.offsetY };
    this.show({ id, position: { value: position, version: 0 }, text: { value: '', version: 0 } }).focus();
    this.reloadOnFailure(this.api.add({ id, position, text: '' }));
  }

  private showOrRender(note: Note): void {
    const shown = this.views.get(note.id);
    if (shown === undefined) {
      this.show(note);
    } else {
      shown.render(note);
    }
  }

  private show(note: Note): NoteView {
    const view = new NoteView(note, {
      moved: edit => this.api.move(note.id, edit).catch(() => view.reset()),
      textEdited: edit => this.api.editText(note.id, edit).catch(() => view.reset()),
      removed: () => this.reloadOnFailure(this.api.remove(note.id)),
    });
    this.views.set(note.id, view);
    this.element.append(view.element);
    return view;
  }

  private hide(id: NoteId): void {
    this.views.get(id)?.element.remove();
    this.views.delete(id);
  }

  private reloadOnFailure(request: Promise<void>): void {
    request.catch(() => this.load());
  }
}
