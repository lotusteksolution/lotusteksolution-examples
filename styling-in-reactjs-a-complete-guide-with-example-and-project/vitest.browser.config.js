import react from '@vitejs/plugin-react'
import { playwright } from '@vitest/browser-playwright'
import { defineConfig } from 'vitest/config'

// Runs in the Google Chrome installed on your machine, because only a real
// browser applies the full CSS cascade.
export default defineConfig({
  plugins: [react()],
  test: {
    include: ['tests/browser/*.browser.jsx'],
    browser: {
      enabled: true,
      headless: true,
      screenshotFailures: false,
      provider: playwright({ launchOptions: { channel: 'chrome' } }),
      instances: [{ browser: 'chromium' }],
    },
  },
})
