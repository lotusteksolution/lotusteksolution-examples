import { execFileSync, spawn } from "node:child_process";

const next = "node_modules/next/dist/bin/next";
export const baseUrl = "http://localhost:3210";

// Test the real production build: dev mode does not show real bundles.
export default async function setup() {
  const env = { ...process.env, NODE_ENV: "production" as const, NEXT_TELEMETRY_DISABLED: "1" };
  execFileSync(process.execPath, [next, "build"], { env, stdio: "inherit" });
  const server = spawn(process.execPath, [next, "start", "-p", "3210"], { env, stdio: "ignore" });

  for (let attempt = 0; ; attempt++) {
    try {
      await fetch(baseUrl);
      break;
    } catch (error) {
      if (attempt === 50) {
        server.kill();
        throw error;
      }
      await new Promise((resolve) => setTimeout(resolve, 200));
    }
  }
  return () => {
    server.kill();
  };
}
