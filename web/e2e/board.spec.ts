import { expect } from '@playwright/test';
import { test } from './boardTest';

test('a note added on the board is still there after a reload', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });
  await board.editText('buy milk');

  await board.reload();

  await expect.poll(() => board.getNotes()).toEqual([{ x: 100, y: 100, text: 'buy milk' }]);
});

test('a removed note is gone from the board', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });

  await board.removeNote(0);

  await expect.poll(() => board.getNotes()).toEqual([]);
});

test('undo takes a note that was just added off the board', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });

  await board.undo();

  await expect.poll(() => board.getNotes()).toEqual([]);
});

test('undo brings a removed note back as it was, in its place', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });
  await board.editText('buy milk');
  await board.addNote({ x: 300, y: 100 });
  await board.removeNote(0);

  await board.undo();

  await expect.poll(() => board.getNotes()).toEqual([
    { x: 100, y: 100, text: 'buy milk' },
    { x: 300, y: 100, text: '' },
  ]);
});

test('undo moves a note back to where it was', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });
  await board.moveNote({ x: 300, y: 200 });

  await board.undo();

  await expect.poll(() => board.getNotes()).toEqual([{ x: 100, y: 100, text: '' }]);
});

test('undo brings back the previous text of a note', async ({ board }) => {
  await board.addNote({ x: 100, y: 100 });
  await board.editText('buy milk');
  await board.editText('buy bread');

  await board.undo();

  await expect.poll(() => board.getNotes()).toEqual([{ x: 100, y: 100, text: 'buy milk' }]);
});
