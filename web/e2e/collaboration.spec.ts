import { expect } from '@playwright/test';
import { BoardWindow } from './BoardWindow';
import { expectNotes, test } from './boardTest';

const START = { x: 100, y: 100 };

test('a note added in one window appears in the other', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');

  await expectNotes([alice, bob], [{ ...START, text: 'buy milk' }]);
});

test('notes added in both windows at once are both kept', async ({ alice, bob }) => {
  await Promise.all([alice.addNote(START, 'from alice'), bob.addNote({ x: 400, y: 300 }, 'from bob')]);

  await expectNotes([alice, bob], [{ ...START, text: 'from alice' }, { x: 400, y: 300, text: 'from bob' }]);
});

test('a move and a text edit made at the same time are both kept', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');
  await expectNotes([bob], [{ ...START, text: 'buy milk' }]);

  await alice.grabNote();
  await alice.dragNoteTo({ x: 400, y: 300 });
  await bob.typeInNote('buy bread');
  await bob.leaveNote();
  await alice.dropNote();

  await expectNotes([alice, bob], [{ x: 400, y: 300, text: 'buy bread' }]);
});

test('the second of two moves snaps to where the first one put the note', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');
  await expectNotes([bob], [{ ...START, text: 'buy milk' }]);

  await alice.grabNote();
  await alice.dragNoteTo({ x: 50, y: 350 });
  await bob.grabNote();
  await bob.dragNoteTo({ x: 400, y: 100 });
  await bob.dropNote();
  await alice.dropNote();

  await expectNotes([alice, bob], [{ x: 400, y: 100, text: 'buy milk' }]);
});

test('the second of two text edits is replaced by the first one', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');
  await expectNotes([bob], [{ ...START, text: 'buy milk' }]);

  await alice.typeInNote('from alice');
  await bob.typeInNote('from bob');
  await bob.leaveNote();
  await expectNotes([alice], [{ ...START, text: 'from alice' }]);
  await alice.leaveNote();

  await expectNotes([alice, bob], [{ ...START, text: 'from bob' }]);
});

test('a note removed in one window disappears from the other while it is being edited', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');
  await expectNotes([bob], [{ ...START, text: 'buy milk' }]);

  await alice.typeInNote('still typing');
  await bob.removeNote();

  await expectNotes([alice, bob], []);
});

test('removing the same note in both windows at once is not an error', async ({ alice, bob }) => {
  await alice.addNote(START, 'buy milk');
  await expectNotes([bob], [{ ...START, text: 'buy milk' }]);

  await BoardWindow.removeNoteAtOnce([alice, bob]);

  await expectNotes([alice, bob], []);
  expect(alice.getRefusedRequests()).toEqual([]);
  expect(bob.getRefusedRequests()).toEqual([]);
});
