import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import CounterReuseDemo from '../components/CounterReuseDemo.jsx';
import TaskListKeyDemo from '../components/TaskListKeyDemo.jsx';
import RecipientComposerDemo from '../components/RecipientComposerDemo.jsx';
import NestedComponentDemo from '../components/NestedComponentDemo.jsx';

describe('React Virtual DOM reconciliation behavior', () => {
  it('patches only the counter text and reuses the sibling input DOM node', async () => {
    const user = userEvent.setup();
    render(<CounterReuseDemo />);

    const inputBefore = screen.getByLabelText(/uncontrolled note/i);
    await user.type(inputBefore, 'Keep this text');

    await user.click(screen.getByRole('button', { name: /increment/i }));

    expect(screen.getByRole('heading', { name: 'Count: 1' })).toBeInTheDocument();
    const inputAfter = screen.getByLabelText(/uncontrolled note/i);
    expect(inputAfter).toBe(inputBefore);
    expect(inputAfter).toHaveValue('Keep this text');
  });

  it('scrambles row state when prepending with key={index}', async () => {
    const user = userEvent.setup();
    render(<TaskListKeyDemo initialUseStableKeys={false} />);

    const loginNoteInput = screen.getByLabelText('Note for Fix login timeout');
    await user.type(loginNoteInput, 'Check OAuth logs');

    await user.click(screen.getByRole('button', { name: /prepend urgent task/i }));

    // Bug: index 0 kept the old local state, so the new urgent task stole the note.
    expect(screen.getByLabelText('Note for Urgent hotfix #103')).toHaveValue(
      'Check OAuth logs'
    );
    expect(screen.getByLabelText('Note for Fix login timeout')).toHaveValue('');
  });

  it('preserves row state and DOM node identity when prepending with key={task.id}', async () => {
    const user = userEvent.setup();
    render(<TaskListKeyDemo initialUseStableKeys={true} />);

    const loginInputBefore = screen.getByLabelText('Note for Fix login timeout');
    await user.type(loginInputBefore, 'Check OAuth logs');

    await user.click(screen.getByRole('button', { name: /prepend urgent task/i }));

    const loginInputAfter = screen.getByLabelText('Note for Fix login timeout');
    expect(loginInputAfter).toBe(loginInputBefore);
    expect(loginInputAfter).toHaveValue('Check OAuth logs');
    expect(screen.getByLabelText('Note for Urgent hotfix #103')).toHaveValue('');
  });

  it('keeps stale draft state when switching recipients without a key', async () => {
    const user = userEvent.setup();
    render(<RecipientComposerDemo initialResetWithKey={false} />);

    const textareaBefore = screen.getByLabelText('Message to Taylor');
    await user.type(textareaBefore, 'Private note for Taylor');

    await user.click(screen.getByRole('button', { name: 'Maya' }));

    const textareaAfter = screen.getByLabelText('Message to Maya');
    expect(textareaAfter).toBe(textareaBefore);
    expect(textareaAfter).toHaveValue('Private note for Taylor');
  });

  it('resets state and mounts a fresh DOM node when switching recipients with a key', async () => {
    const user = userEvent.setup();
    render(<RecipientComposerDemo initialResetWithKey={true} />);

    const textareaBefore = screen.getByLabelText('Message to Taylor');
    await user.type(textareaBefore, 'Private note for Taylor');

    await user.click(screen.getByRole('button', { name: 'Maya' }));

    const textareaAfter = screen.getByLabelText('Message to Maya');
    expect(textareaAfter).not.toBe(textareaBefore);
    expect(textareaAfter).toHaveValue('');
  });

  it('destroys the DOM node and wipes state when a component is defined inside render', async () => {
    const user = userEvent.setup();
    render(<NestedComponentDemo initialBrokenMode={true} />);

    const inputBefore = screen.getByLabelText(/nested component/i);
    await user.type(inputBefore, 'Unsaved draft');

    await user.click(screen.getByRole('button', { name: /re-render parent/i }));

    const inputAfter = screen.getByLabelText(/nested component/i);
    expect(inputAfter).not.toBe(inputBefore);
    expect(inputAfter).toHaveValue('');
  });

  it('preserves the DOM node and state when the child component is defined at top level', async () => {
    const user = userEvent.setup();
    render(<NestedComponentDemo initialBrokenMode={false} />);

    const inputBefore = screen.getByLabelText(/top-level component/i);
    await user.type(inputBefore, 'Unsaved draft');

    await user.click(screen.getByRole('button', { name: /re-render parent/i }));

    const inputAfter = screen.getByLabelText(/top-level component/i);
    expect(inputAfter).toBe(inputBefore);
    expect(inputAfter).toHaveValue('Unsaved draft');
  });
});
