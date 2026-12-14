import type { Note, Position } from './note.js';

export interface NoteEvents {
  readonly moved: (position: Position) => void;
  readonly textEdited: (text: string) => void;
  readonly removed: () => void;
}

export class NoteView {
  public readonly element = document.createElement('div');
  private readonly handle = document.createElement('div');
  private readonly removeButton = document.createElement('button');
  private readonly textArea = document.createElement('textarea');
  private position: Position = { x: 0, y: 0 };

  public constructor(note: Note, private readonly events: NoteEvents) {
    this.element.className = 'note';
    this.handle.className = 'note-handle';
    this.removeButton.className = 'note-remove';
    this.removeButton.textContent = '×';
    this.removeButton.title = 'Remove note';
    this.textArea.className = 'note-text';
    this.textArea.placeholder = 'Write something';
    const header = document.createElement('div');
    header.className = 'note-header';
    header.append(this.handle, this.removeButton);
    this.element.append(header, this.textArea);

    this.handle.addEventListener('pointerdown', press => this.startDrag(press));
    this.removeButton.addEventListener('click', () => this.events.removed());
    this.textArea.addEventListener('change', () => this.events.textEdited(this.textArea.value));
    this.render(note);
  }

  public render(note: Note): void {
    this.setPosition(note.position);
    this.textArea.value = note.text;
  }

  public focus(): void {
    this.textArea.focus();
  }

  private startDrag(press: PointerEvent): void {
    const origin = this.position;
    const getDraggedPosition = (event: PointerEvent): Position => ({
      x: origin.x + event.clientX - press.clientX,
      y: origin.y + event.clientY - press.clientY,
    });
    const drag = (event: PointerEvent): void => this.setPosition(getDraggedPosition(event));
    const drop = (event: PointerEvent): void => {
      this.handle.removeEventListener('pointermove', drag);
      this.events.moved(getDraggedPosition(event));
    };
    this.handle.setPointerCapture(press.pointerId);
    this.handle.addEventListener('pointermove', drag);
    this.handle.addEventListener('pointerup', drop, { once: true });
  }

  private setPosition(position: Position): void {
    this.position = position;
    this.element.style.left = `${position.x}px`;
    this.element.style.top = `${position.y}px`;
  }
}
