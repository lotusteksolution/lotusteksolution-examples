import { registerUser } from './api.js';

const emptyValues = { name: '', email: '' };

export const initialSignupState = {
  status: 'idle',
  values: emptyValues,
  errors: {},
  message: '',
};

export async function signupAction(previousState, formData) {
  const values = {
    name: String(formData.get('name') ?? '').trim(),
    email: String(formData.get('email') ?? '').trim(),
  };

  const errors = {};
  if (!values.name) errors.name = 'Enter your name.';
  if (!values.email.includes('@')) errors.email = 'Enter a valid email address.';
  if (Object.keys(errors).length > 0) {
    return { status: 'error', values, errors, message: '' };
  }

  try {
    const result = await registerUser(values);
    if (!result.ok) {
      return { status: 'error', values, errors: { email: result.message }, message: '' };
    }
  } catch {
    return {
      status: 'error',
      values,
      errors: {},
      message: 'Could not reach the server. Please try again.',
    };
  }

  return {
    status: 'success',
    values: emptyValues,
    errors: {},
    message: `Welcome, ${values.name}!`,
  };
}
