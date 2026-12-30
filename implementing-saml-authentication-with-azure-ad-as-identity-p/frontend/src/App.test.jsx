import { fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import App from "./App.jsx";

const admin = { username: "mai@example.com", name: "Mai Tran", email: "mai@example.com", roles: ["USER", "ADMIN"] };
const reply = (status, body) => new Response(body ? JSON.stringify(body) : null, { status });

beforeEach(() => {
  document.cookie = "XSRF-TOKEN=token-123";
  vi.stubGlobal("fetch", vi.fn());
});
afterEach(() => vi.unstubAllGlobals());

test("a 401 shows a real link to the SAML login, not a fetch", async () => {
  fetch.mockResolvedValueOnce(reply(401));
  render(<App />);

  const link = await screen.findByRole("button", { name: "Sign in with Microsoft" });
  expect(link).toHaveAttribute("href", "/saml2/authenticate/entra");
  expect(fetch).toHaveBeenCalledTimes(1);
});

test("users without the ADMIN role do not see the form", async () => {
  fetch.mockResolvedValueOnce(reply(200, { ...admin, roles: ["USER"] }));
  render(<App />);

  expect(await screen.findByText("Mai Tran")).toBeInTheDocument();
  expect(screen.queryByLabelText("New announcement")).not.toBeInTheDocument();
});

test("publishing sends the CSRF token from the cookie", async () => {
  fetch.mockResolvedValueOnce(reply(200, admin)).mockResolvedValueOnce(reply(201, { text: "Hi" }));
  render(<App />);

  fireEvent.change(await screen.findByLabelText("New announcement"), { target: { value: "Hi" } });
  fireEvent.click(screen.getByRole("button", { name: "Publish" }));

  expect(await screen.findByText("Published")).toBeInTheDocument();
  const [url, options] = fetch.mock.calls[1];
  expect(url).toBe("/api/announcements");
  expect(options.headers["X-XSRF-TOKEN"]).toBe("token-123");
});

test("signing out brings back the login link", async () => {
  fetch.mockResolvedValueOnce(reply(200, admin)).mockResolvedValueOnce(reply(204));
  render(<App />);

  fireEvent.click(await screen.findByRole("button", { name: "Sign out" }));

  expect(await screen.findByText("You are signed out")).toBeInTheDocument();
});
