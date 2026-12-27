export interface Config {
  port: number;
  apiKey: string;
}

// A compiled binary does not read .env by default, so every value
// comes from the real process environment and is checked up front.
export function loadConfig(env: Record<string, string | undefined>): Config {
  const port = Number(env.PORT ?? "3000");
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    throw new Error(`PORT must be an integer between 1 and 65535, got "${env.PORT}"`);
  }

  const apiKey = env.API_KEY;
  if (!apiKey) {
    throw new Error("API_KEY is not set (a compiled binary does not load .env files)");
  }

  return { port, apiKey };
}
