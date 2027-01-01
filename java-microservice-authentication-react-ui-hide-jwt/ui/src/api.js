export const LOGIN_URL = "/oauth2/authorization/keycloak";

function csrfToken() {
  const cookie = document.cookie
    .split("; ")
    .find((c) => c.startsWith("XSRF-TOKEN="));
  return cookie ? decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) : "";
}

export async function api(path, options = {}) {
  const method = (options.method ?? "GET").toUpperCase();
  const headers = new Headers(options.headers);
  if (method !== "GET" && method !== "HEAD") {
    headers.set("X-XSRF-TOKEN", csrfToken());
  }

  const response = await fetch(path, { ...options, method, headers });
  if (response.status === 401) {
    window.location.assign(LOGIN_URL);
  }
  if (!response.ok) {
    throw new Error(`${method} ${path} failed: ${response.status}`);
  }
  return response;
}

export async function logout() {
  const response = await api("/logout", { method: "POST" });
  window.location.assign(response.headers.get("Location") ?? "/");
}
