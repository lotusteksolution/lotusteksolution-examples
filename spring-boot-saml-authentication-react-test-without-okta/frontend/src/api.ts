export type Me = { username: string; displayName: string; roles: string[] };
export type Payslip = { month: string; status: string };

/** The backend starts the SAML login here. Navigate to it, never fetch it. */
export const LOGIN_URL = '/saml2/authenticate/company';

/** null means "not signed in", which is a normal answer, not an error. */
export async function fetchMe(): Promise<Me | null> {
  const response = await fetch('/api/me');
  if (response.status === 401) return null;
  if (!response.ok) throw new Error(`GET /api/me failed: ${response.status}`);
  return response.json();
}

export async function fetchPayslips(): Promise<Payslip[]> {
  const response = await fetch('/api/payroll');
  if (!response.ok) throw new Error(`GET /api/payroll failed: ${response.status}`);
  return response.json();
}

export async function logout(): Promise<void> {
  const token = document.cookie
    .split('; ')
    .find((cookie) => cookie.startsWith('XSRF-TOKEN='))
    ?.slice('XSRF-TOKEN='.length);
  const response = await fetch('/logout', {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token ?? '' },
  });
  if (!response.ok) throw new Error(`POST /logout failed: ${response.status}`);
}
