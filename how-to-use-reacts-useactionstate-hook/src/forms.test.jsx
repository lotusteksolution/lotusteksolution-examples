import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { registerUser } from './api.js';
import ForgetfulForm from './ForgetfulForm.jsx';
import SignupForm from './SignupForm.jsx';

vi.mock('./api.js', () => ({ registerUser: vi.fn() }));

beforeEach(() => {
  registerUser.mockReset();
});
afterEach(cleanup);

async function fillAndSubmit(name, email) {
  const user = userEvent.setup();
  if (name) await user.type(screen.getByLabelText('Name'), name);
  if (email) await user.type(screen.getByLabelText('Email'), email);
  await user.click(screen.getByRole('button'));
}

test('React clears the field when the action returns an error without the values', async () => {
  const user = userEvent.setup();
  render(<ForgetfulForm />);
  await user.type(screen.getByLabelText('Work email'), 'ada.example.com');
  await user.click(screen.getByRole('button'));

  expect(await screen.findByText('Enter a valid email address.')).toBeTruthy();
  expect(screen.getByLabelText('Work email').value).toBe('');
});

test('keeps what the user typed when validation fails', async () => {
  render(<SignupForm />);
  await fillAndSubmit('Ada', 'ada.example.com');

  expect(await screen.findByText('Enter a valid email address.')).toBeTruthy();
  expect(screen.getByLabelText('Name').value).toBe('Ada');
  expect(screen.getByLabelText('Email').value).toBe('ada.example.com');
  expect(registerUser).not.toHaveBeenCalled();
});

test('shows an error from the server and keeps the input', async () => {
  registerUser.mockResolvedValue({ ok: false, message: 'That email is already registered.' });
  render(<SignupForm />);
  await fillAndSubmit('Ada', 'taken@example.com');

  expect(await screen.findByText('That email is already registered.')).toBeTruthy();
  expect(screen.getByLabelText('Email').value).toBe('taken@example.com');
});

test('turns a network failure into a message instead of a crash', async () => {
  registerUser.mockRejectedValue(new Error('offline'));
  render(<SignupForm />);
  await fillAndSubmit('Ada', 'ada@example.com');

  expect(await screen.findByText('Could not reach the server. Please try again.')).toBeTruthy();
  expect(screen.getByLabelText('Name').value).toBe('Ada');
});

test('disables the button while pending, then clears the form on success', async () => {
  let finish;
  registerUser.mockReturnValue(new Promise((resolve) => (finish = resolve)));
  render(<SignupForm />);
  await fillAndSubmit('Ada', 'ada@example.com');

  expect(screen.getByRole('button', { name: 'Signing up...' }).disabled).toBe(true);

  finish({ ok: true });
  expect(await screen.findByText('Welcome, Ada!')).toBeTruthy();
  expect(screen.getByRole('button', { name: 'Sign up' }).disabled).toBe(false);
  expect(screen.getByLabelText('Name').value).toBe('');
  expect(screen.getByLabelText('Email').value).toBe('');
});
