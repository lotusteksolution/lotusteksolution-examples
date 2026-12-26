import { beforeEach, describe, expect, it, vi } from 'vitest';
import { NextRequest } from 'next/server';

// `server-only` throws outside a React Server environment; it is a no-op here.
vi.mock('server-only', () => ({}));

// Fake the request cookies that Next.js would hand to the Server Action.
let cookieJar = new Map();
vi.mock('next/headers', () => ({
  cookies: async () => ({
    get: (name) => (cookieJar.has(name) ? { name, value: cookieJar.get(name) } : undefined),
  }),
}));

const { deleteProject } = await import('../app/actions.js');
const { proxy } = await import('../proxy.js');
const { legacyProxy } = await import('../legacy-proxy.js');
const { db } = await import('../lib/db.js');

function form(projectId) {
  const data = new FormData();
  data.set('projectId', projectId);
  return data;
}

const HOUR = 60 * 60 * 1000;

beforeEach(async () => {
  cookieJar = new Map();
  db.reset();
  await db.sessions.create({ id: 'sess-alice', userId: 'alice', role: 'member', expiresAt: Date.now() + HOUR });
  await db.sessions.create({ id: 'sess-old', userId: 'alice', role: 'member', expiresAt: Date.now() - HOUR });
  await db.projects.create({ id: 'p1', ownerId: 'alice' });
  await db.projects.create({ id: 'p2', ownerId: 'bob' });
});

describe('proxy (optimistic check)', () => {
  it('redirects to /login when there is no session cookie', () => {
    const res = proxy(new NextRequest('https://app.test/projects/p1'));
    expect(res.status).toBe(307);
    expect(res.headers.get('location')).toBe('https://app.test/login?next=%2Fprojects%2Fp1');
  });

  it('lets any session cookie through, even a forged one', () => {
    const req = new NextRequest('https://app.test/projects/p1', {
      headers: { cookie: 'session=made-up-value' },
    });
    const res = proxy(req);
    expect(res.headers.get('x-middleware-next')).toBe('1');
  });
});

describe('legacy proxy is not a boundary', () => {
  it('passes a direct POST that carries no credentials at all', () => {
    const req = new NextRequest('https://app.test/projects', { method: 'POST' });
    const res = legacyProxy(req);
    expect(res.headers.get('x-middleware-next')).toBe('1');
  });
});

describe('deleteProject Server Action (the real boundary)', () => {
  it('rejects a call with no session, even if Proxy never ran', async () => {
    const result = await deleteProject(null, form('p1'));
    expect(result).toEqual({ ok: false, error: 'Please sign in again.' });
    expect(await db.projects.findById('p1')).not.toBeNull();
  });

  it('rejects a forged cookie that Proxy would have let through', async () => {
    cookieJar.set('session', 'made-up-value');
    const result = await deleteProject(null, form('p1'));
    expect(result.error).toBe('Please sign in again.');
    expect(await db.projects.findById('p1')).not.toBeNull();
  });

  it('rejects an expired session', async () => {
    cookieJar.set('session', 'sess-old');
    const result = await deleteProject(null, form('p1'));
    expect(result.error).toBe('Please sign in again.');
  });

  it("refuses to delete another user's project", async () => {
    cookieJar.set('session', 'sess-alice');
    const result = await deleteProject(null, form('p2'));
    expect(result).toEqual({ ok: false, error: 'You cannot delete this project.' });
    expect(await db.projects.findById('p2')).not.toBeNull();
  });

  it('deletes the project when the owner calls it', async () => {
    cookieJar.set('session', 'sess-alice');
    const result = await deleteProject(null, form('p1'));
    expect(result).toEqual({ ok: true, error: null });
    expect(await db.projects.findById('p1')).toBeNull();
  });
});
