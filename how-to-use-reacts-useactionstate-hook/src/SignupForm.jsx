import { useActionState } from 'react';
import { initialSignupState, signupAction } from './signupAction.js';

export default function SignupForm() {
  const [state, formAction, isPending] = useActionState(signupAction, initialSignupState);

  return (
    <form action={formAction} noValidate>
      <label htmlFor="name">Name</label>
      <input
        id="name"
        name="name"
        defaultValue={state.values.name}
        aria-invalid={Boolean(state.errors.name)}
        aria-describedby="name-error"
      />
      <p id="name-error">{state.errors.name}</p>

      <label htmlFor="email">Email</label>
      <input
        id="email"
        name="email"
        type="email"
        defaultValue={state.values.email}
        aria-invalid={Boolean(state.errors.email)}
        aria-describedby="email-error"
      />
      <p id="email-error">{state.errors.email}</p>

      <button type="submit" disabled={isPending}>
        {isPending ? 'Signing up...' : 'Sign up'}
      </button>

      <p role="status">{state.message}</p>
    </form>
  );
}
