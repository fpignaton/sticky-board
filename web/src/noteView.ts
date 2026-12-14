import type { Edit, Note, Position, Versioned } from './note.js';

export interface NoteEvents {
  readonly moved: (edit: Edit<Position>) => void;
  readonly textEdited: (edit: Edit<string>) => void;
  readonly removed: () => void;
}

const template = document.querySelector<HTMLTemplateElement>('#note-template')!;

export class NoteView {
  public readonly element = document.importNode(template.content, true).querySelector<HTMLElement>('.note')!;
  private readonly handle = this.element.querySelector<HTMLElement>('.note-handle')!;
  private readonly textArea = this.element.querySelector<HTMLTextAreaElement>('.note-text')!;
  private editedText: Versioned<string> | undefined;

  public constructor(private note: Note, private readonly events: NoteEvents) {
    this.handle.addEventListener('pointerdown', press => this.startDrag(press));
    this.element.querySelector('.note-remove')!.addEventListener('click', () => this.events.removed());
    this.textArea.addEventListener('focus', () => this.startTextEdit());
    this.textArea.addEventListener('blur', () => this.endTextEdit());
    this.reset();
  }

  public render(note: Note): void {
    this.note = note;
    this.reset();
  }

  public reset(): void {
    this.setPosition(this.note.position.value);
    if (this.editedText === undefined) {
      this.textArea.value = this.note.text.value;
    }
  }

  public focus(): void {
    this.textArea.focus();
  }

  private startDrag(press: PointerEvent): void {
    const { value: origin, version: baseVersion } = this.note.position;
    const getDraggedPosition = (event: PointerEvent): Position => ({
      x: origin.x + event.clientX - press.clientX,
      y: origin.y + event.clientY - press.clientY,
    });
    const gesture = new AbortController();
    const options = { signal: gesture.signal };
    this.handle.setPointerCapture(press.pointerId);
    this.handle.addEventListener('pointermove', event => this.setPosition(getDraggedPosition(event)), options);
    this.handle.addEventListener('pointerup', event => {
      gesture.abort();
      this.events.moved({ baseVersion, value: getDraggedPosition(event) });
    }, options);
    this.handle.addEventListener('pointercancel', () => {
      gesture.abort();
      this.reset();
    }, options);
  }

  private startTextEdit(): void {
    this.editedText = this.note.text;
  }

  private endTextEdit(): void {
    const edited = this.editedText;
    this.editedText = undefined;
    if (edited === undefined || edited.value === this.textArea.value) {
      this.reset();
    } else {
      this.events.textEdited({ baseVersion: edited.version, value: this.textArea.value });
    }
  }

  private setPosition(position: Position): void {
    this.element.style.left = `${position.x}px`;
    this.element.style.top = `${position.y}px`;
  }
}
