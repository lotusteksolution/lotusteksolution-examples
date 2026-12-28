import { defineConfig } from 'vitest/config'

// cacheSignal() only works in the server build of React, which Node picks
// when the "react-server" condition is on.
export default defineConfig({
  ssr: {
    resolve: {
      conditions: ['react-server', 'module', 'node', 'development|production'],
      externalConditions: ['react-server', 'node'],
    },
  },
  test: {
    environment: 'node',
    include: ['test/**/*.test.tsx'],
    execArgv: ['--conditions=react-server'],
  },
})
