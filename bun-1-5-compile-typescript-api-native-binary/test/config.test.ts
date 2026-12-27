import { describe, expect, it } from "vitest";
import { loadConfig } from "../src/config";

describe("loadConfig", () => {
  it("reads PORT and API_KEY from the environment", () => {
    expect(loadConfig({ PORT: "8080", API_KEY: "k" })).toEqual({ port: 8080, apiKey: "k" });
  });

  it("defaults the port to 3000", () => {
    expect(loadConfig({ API_KEY: "k" }).port).toBe(3000);
  });

  it("fails fast when API_KEY is missing instead of relying on .env", () => {
    expect(() => loadConfig({ PORT: "3000" })).toThrow(/API_KEY is not set/);
  });

  it("rejects a port that is not a number", () => {
    expect(() => loadConfig({ PORT: "abc", API_KEY: "k" })).toThrow(/PORT must be an integer/);
  });
});
