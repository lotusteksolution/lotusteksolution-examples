import 'server-only';
import { cache } from 'react';
import { cookies } from 'next/headers';
import { db } from './db.js';

export const SESSION_COOKIE = 'session';

// The secure check: the cookie value must match a live session in the database.
export const verifySession = cache(async () => {
  const cookieStore = await cookies();
  const sessionId = cookieStore.get(SESSION_COOKIE)?.value;
  if (!sessionId) return null;

  const session = await db.sessions.findById(sessionId);
  if (!session || session.expiresAt < Date.now()) return null;

  return { userId: session.userId, role: session.role };
});
