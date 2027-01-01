import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, render, screen } from "@testing-library/react";
import { AuthGate, useUser } from "./AuthGate";
import { api, LOGIN_URL, logout } from "./api";

function UserBadge() {
  const user = useUser();
  return <p>Signed in as {user.name}</p>;
}

describe("BFF React auth integration", () => {
  const assign = vi.fn();

  beforeEach(() => {
    localStorage.clear();
    document.cookie = "XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/";
    Object.defineProperty(window, "location", {
      value: { assign },
      writable: true,
    });
    assign.mockReset();
  });

  afterEach(() => {
    cleanup();
    vi.restoreAllMocks();
  });

  it("shows a login link on 401 without touching localStorage", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response(null, { status: 401 })
    );

    render(
      <AuthGate>
        <UserBadge />
      </AuthGate>
    );

    const link = await screen.findByRole("link", { name: "Log in" });
    expect(link.getAttribute("href")).toBe(LOGIN_URL);
    expect(localStorage.length).toBe(0);
  });

  it("renders protected content when /bff/me returns user details", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response(JSON.stringify({ name: "ana", roles: ["USER"] }), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      })
    );

    render(
      <AuthGate>
        <UserBadge />
      </AuthGate>
    );

    expect(await screen.findByText("Signed in as ana")).toBeTruthy();
    expect(localStorage.length).toBe(0);
  });

  it("attaches X-XSRF-TOKEN on POST and follows Location on logout", async () => {
    document.cookie = "XSRF-TOKEN=csrf-abc-123; path=/";
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response(null, {
        status: 202,
        headers: { Location: "http://localhost:9090/realms/shop/logout" },
      })
    );

    await logout();

    expect(fetchMock).toHaveBeenCalledTimes(1);
    const [path, init] = fetchMock.mock.calls[0];
    expect(path).toBe("/logout");
    expect(init.method).toBe("POST");
    expect(init.headers.get("X-XSRF-TOKEN")).toBe("csrf-abc-123");
    expect(assign).toHaveBeenCalledWith("http://localhost:9090/realms/shop/logout");
  });

  it("omits X-XSRF-TOKEN on GET requests and redirects to login on 401", async () => {
    document.cookie = "XSRF-TOKEN=csrf-abc-123; path=/";
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response(null, { status: 401 })
    );

    await expect(api("/api/orders")).rejects.toThrow("GET /api/orders failed: 401");

    const [, init] = fetchMock.mock.calls[0];
    expect(init.headers.get("X-XSRF-TOKEN")).toBeNull();
    expect(assign).toHaveBeenCalledWith(LOGIN_URL);
  });
});
