'use client';

import { useActionState } from 'react';

const initialState = { ok: false, error: null };

export function DeleteProjectButton({ projectId, action }) {
  const [state, formAction, isPending] = useActionState(action, initialState);

  return (
    <form action={formAction}>
      <input type="hidden" name="projectId" value={projectId} />
      <button type="submit" disabled={isPending}>
        {isPending ? 'Deleting...' : 'Delete project'}
      </button>
      {state.error && <p role="alert">{state.error}</p>}
      {state.ok && <p role="status">Project deleted.</p>}
    </form>
  );
}
