import { defineConfig } from 'vitest/config'

// Kept apart from vite.config.ts: the tests run against the production build,
// so they must not go through the RSC plugin themselves.
export default defineConfig({
  test: {
    include: ['test/**/*.test.ts'],
    env: { NODE_ENV: 'production' }, // the built server picks its React by this
    globalSetup: './test/build-app.ts',
    testTimeout: 30_000,
  },
})
