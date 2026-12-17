import type { Note, NoteId, Position } from './note.js';

export interface NoteEvents {
  readonly moved: (position: Position) => void;
  readonly textEdited: (text: string) => void;
  readonly removed: () => void;
}

const template = document.querySelector<HTMLTemplateElement>('#note-template')!;

export class NoteView {
  public readonly element = document.importNode(template.content, true).querySelector<HTMLElement>('.note')!;
  private readonly handle = this.element.querySelector<HTMLElement>('.note-handle')!;
  private readonly textArea = this.element.querySelector<HTMLTextAreaElement>('.note-text')!;
  private readonly id: NoteId;
  private position: Position = { x: 0, y: 0 };

  public constructor(note: Note, private readonly events: NoteEvents) {
    this.id = note.id;
    this.handle.addEventListener('pointerdown', press => this.startDrag(press));
    this.element.querySelector('.note-remove')!.addEventListener('click', () => this.events.removed());
    this.textArea.addEventListener('change', () => this.events.textEdited(this.textArea.value));
    this.render(note);
  }

  public render(note: Note): void {
    this.setPosition(note.position);
    this.textArea.value = note.text;
  }

  public move(position: Position): void {
    this.render({ ...this.getNote(), position });
  }

  public editText(text: string): void {
    this.render({ ...this.getNote(), text });
  }

  public focus(): void {
    this.textArea.focus();
  }

  private getNote(): Note {
    return { id: this.id, position: this.position, text: this.textArea.value };
  }

  private startDrag(press: PointerEvent): void {
    const origin = this.position;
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
      this.events.moved(getDraggedPosition(event));
    }, options);
    this.handle.addEventListener('pointercancel', () => {
      gesture.abort();
      this.setPosition(origin);
    }, options);
  }

  private setPosition(position: Position): void {
    this.position = position;
    this.element.style.left = `${position.x}px`;
    this.element.style.top = `${position.y}px`;
  }
}
