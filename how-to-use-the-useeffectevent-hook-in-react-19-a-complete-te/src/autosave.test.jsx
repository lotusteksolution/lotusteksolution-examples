import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import AutoSaveForm from './AutoSaveForm.jsx';
import IdleSaveForm from './IdleSaveForm.jsx';
import StaleForm from './broken/StaleForm.jsx';
import RestartingForm from './broken/RestartingForm.jsx';
import EventInDepsForm from './broken/EventInDepsForm.jsx';

beforeEach(() => {
  vi.useFakeTimers();
});

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
  vi.useRealTimers();
});

const wait = (ms) => act(() => vi.advanceTimersByTime(ms));

const type = (value) =>
  fireEvent.change(screen.getByRole('textbox'), { target: { value } });

// One change per second, so there is never a 3-second pause.
function typeWithoutPausing(words) {
  for (const word of words) {
    type(word);
    wait(1000);
  }
}

test('broken: an empty dependency array saves stale text', () => {
  const saveDraft = vi.fn();
  render(<StaleForm saveDraft={saveDraft} />);
  type('hello');
  wait(3000);
  expect(saveDraft).toHaveBeenCalledExactlyOnceWith('');
});

test('broken: text in the dependencies never saves while typing', () => {
  const saveDraft = vi.fn();
  render(<RestartingForm saveDraft={saveDraft} />);
  typeWithoutPausing(['a', 'ab', 'abc', 'abcd', 'abcde', 'abcdef']);
  expect(saveDraft).not.toHaveBeenCalled();
});

test('broken: an Effect Event in the dependencies saves in a loop', () => {
  const saveDraft = vi.fn();
  render(<EventInDepsForm saveDraft={saveDraft} />);
  for (let i = 0; i < 4; i++) wait(3000);
  expect(saveDraft).toHaveBeenCalledTimes(4); // nobody typed anything
});

test('fixed: saves the latest text while the user keeps typing', () => {
  const saveDraft = vi.fn();
  const startTimer = vi.spyOn(globalThis, 'setInterval');
  render(<AutoSaveForm saveDraft={saveDraft} />);
  typeWithoutPausing(['a', 'ab', 'abc', 'abcd', 'abcde', 'abcdef']);

  expect(saveDraft.mock.calls).toEqual([['abc'], ['abcdef']]);
  expect(startTimer.mock.calls.filter(([, ms]) => ms === 3000)).toHaveLength(1);
});

test('fixed: does not save again when nothing changed', () => {
  const saveDraft = vi.fn();
  render(<AutoSaveForm saveDraft={saveDraft} />);
  type('hello');
  wait(12000);
  expect(saveDraft).toHaveBeenCalledExactlyOnceWith('hello');
});

test('fixed: a new interval restarts the timer', () => {
  const saveDraft = vi.fn();
  const { rerender } = render(<AutoSaveForm saveDraft={saveDraft} />);
  type('hello');
  rerender(<AutoSaveForm saveDraft={saveDraft} everyMs={500} />);
  wait(500);
  expect(saveDraft).toHaveBeenCalledExactlyOnceWith('hello');
});

test('idle save: typing restarts the wait', () => {
  const saveNote = vi.fn();
  render(<IdleSaveForm saveNote={saveNote} />);
  type('he');
  wait(2000);
  type('hello');
  wait(2000);
  expect(saveNote).not.toHaveBeenCalled();
  wait(1000);
  expect(saveNote).toHaveBeenCalledExactlyOnceWith({
    folder: 'Inbox',
    text: 'hello',
  });
});

test('idle save: changing the folder does not restart the wait', () => {
  const saveNote = vi.fn();
  render(<IdleSaveForm saveNote={saveNote} />);
  type('hello');
  wait(2000);
  fireEvent.change(screen.getByRole('combobox'), { target: { value: 'Work' } });
  wait(1000);
  expect(saveNote).toHaveBeenCalledExactlyOnceWith({
    folder: 'Work',
    text: 'hello',
  });
});
