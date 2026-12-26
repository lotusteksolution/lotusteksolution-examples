// @vitest-environment jsdom
import { afterEach, describe, expect, it } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { DeleteProjectButton } from '../app/DeleteProjectButton.jsx';

afterEach(cleanup);

describe('DeleteProjectButton', () => {
  it('shows the error the Server Action returns', async () => {
    const action = async () => ({ ok: false, error: 'You cannot delete this project.' });
    render(<DeleteProjectButton projectId="p2" action={action} />);

    fireEvent.click(screen.getByRole('button', { name: 'Delete project' }));

    expect(await screen.findByRole('alert')).toHaveProperty(
      'textContent',
      'You cannot delete this project.',
    );
  });

  it('sends the project id in the form data', async () => {
    let received = null;
    const action = async (prevState, formData) => {
      received = formData.get('projectId');
      return { ok: true, error: null };
    };
    render(<DeleteProjectButton projectId="p1" action={action} />);

    fireEvent.click(screen.getByRole('button', { name: 'Delete project' }));

    expect(await screen.findByRole('status')).toHaveProperty('textContent', 'Project deleted.');
    expect(received).toBe('p1');
  });
});
