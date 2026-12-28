import { startTransition, useActionState } from 'react';
import { saveCount } from './api.js';

function getNextCount(count, action) {
  switch (action) {
    case 'INCREMENT':
      return count + 1;
    case 'DECREMENT':
      return count - 1;
    case 'RESET':
      return 0;
    default:
      throw new Error(`Unknown action: ${action}`);
  }
}

async function countAction(previousState, action) {
  const count = getNextCount(previousState.count, action);
  try {
    await saveCount(count);
    return { count, error: null };
  } catch {
    return { count: previousState.count, error: 'Could not save the count.' };
  }
}

export default function Counter() {
  const [state, dispatch, isPending] = useActionState(countAction, {
    count: 0,
    error: null,
  });

  function send(action) {
    startTransition(() => {
      dispatch(action);
    });
  }

  return (
    <section>
      <h2>Count: {state.count}</h2>
      <button onClick={() => send('INCREMENT')}>Increment</button>
      <button onClick={() => send('DECREMENT')}>Decrement</button>
      <button onClick={() => send('RESET')}>Reset</button>
      <p role="status">{isPending ? 'Saving...' : state.error}</p>
    </section>
  );
}
