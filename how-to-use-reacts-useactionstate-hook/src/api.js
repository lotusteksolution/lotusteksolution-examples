// A stand-in for your backend, so the demo runs without a server.
const takenEmails = new Set(['taken@example.com']);

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

export async function registerUser({ email }) {
  await wait(800);
  if (takenEmails.has(email)) {
    return { ok: false, message: 'That email is already registered.' };
  }
  takenEmails.add(email);
  return { ok: true };
}

export async function saveCount(count) {
  await wait(300);
  if (count > 5) {
    throw new Error('Limit reached');
  }
}
