import { NextResponse } from 'next/server';

// Optimistic check only: "is there a session cookie at all?"
// No database calls, no roles, no query-string rules.
export function proxy(request) {
  const hasSession = request.cookies.has('session');
  if (!hasSession) {
    const loginUrl = new URL('/login', request.url);
    loginUrl.searchParams.set('next', request.nextUrl.pathname);
    return NextResponse.redirect(loginUrl);
  }
  return NextResponse.next();
}

export const config = {
  matcher: ['/dashboard/:path*', '/projects/:path*'],
};
