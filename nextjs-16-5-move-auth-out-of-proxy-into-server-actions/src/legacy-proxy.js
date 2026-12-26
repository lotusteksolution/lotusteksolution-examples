import { NextResponse } from 'next/server';

// BEFORE: authorization rules living in Proxy. Do not copy this.
// It decides access from the cookie and the query string, and the
// page and actions behind it trust that the decision was made.
export function legacyProxy(request) {
  const role = request.cookies.get('role')?.value;
  const view = request.nextUrl.searchParams.get('view');

  if (view === 'admin' && role !== 'admin') {
    return new NextResponse('Forbidden', { status: 403 });
  }
  return NextResponse.next();
}
