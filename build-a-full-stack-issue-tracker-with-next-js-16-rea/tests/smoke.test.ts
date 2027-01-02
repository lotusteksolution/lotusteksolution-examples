import { describe, expect, it } from "vitest";
import nextConfig from "../next.config";

describe("starter workspace", () => {
  it("loads Next.js configuration cleanly", () => {
    expect(nextConfig).toBeDefined();
    expect(typeof nextConfig).toBe("object");
  });
});
