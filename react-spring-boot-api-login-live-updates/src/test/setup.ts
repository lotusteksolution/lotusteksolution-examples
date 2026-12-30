import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'
import { FakeEventSource } from './fakeEventSource'

// Recharts measures its container, and jsdom has no layout.
globalThis.ResizeObserver = class {
  observe() {}
  unobserve() {}
  disconnect() {}
}

globalThis.EventSource = FakeEventSource as unknown as typeof EventSource

afterEach(() => cleanup())
