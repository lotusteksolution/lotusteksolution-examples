import { useActionState } from 'react';

function checkEmail(previousError, formData) {
  const email = String(formData.get('email') ?? '');
  return email.includes('@') ? null : 'Enter a valid email address.';
}

export default function ForgetfulForm() {
  const [error, formAction] = useActionState(checkEmail, null);

  return (
    <form action={formAction}>
      <label htmlFor="forgetful-email">Work email</label>
      <input id="forgetful-email" name="email" />
      <button type="submit">Check</button>
      <p>{error}</p>
    </form>
  );
}
