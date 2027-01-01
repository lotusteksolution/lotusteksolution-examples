import { defineConfig } from "vitest/config";

export default defineConfig({
  test: {
    include: ["tests/**/*.test.ts"],
    globalSetup: "./tests/build-and-start.ts",
    testTimeout: 20_000,
    hookTimeout: 180_000,
  },
});
