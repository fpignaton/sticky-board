export interface Position {
  readonly x: number;
  readonly y: number;
}

export interface Note {
  readonly id: string;
  readonly position: Position;
  readonly text: string;
}
