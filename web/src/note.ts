const ids = new Map<string, NoteId>();

export class NoteId {
  private constructor(private readonly value: string) {}

  public static valueOf(value: string): NoteId {
    const id = ids.get(value) ?? new NoteId(value);
    ids.set(value, id);
    return id;
  }

  public toString(): string {
    return this.value;
  }
}

export interface Position {
  readonly x: number;
  readonly y: number;
}

export interface Note {
  readonly id: NoteId;
  readonly position: Position;
  readonly text: string;
}

export interface NoteRemoved {
  readonly id: NoteId;
}
