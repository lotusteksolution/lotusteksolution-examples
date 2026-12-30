import { act } from '@testing-library/react'

// jsdom has no EventSource, so tests use this one and decide when something arrives.
export class FakeEventSource extends EventTarget {
  static readonly CLOSED = 2
  static latest: FakeEventSource

  readyState = 0
  onopen?: () => void
  onerror?: () => void

  constructor() {
    super()
    FakeEventSource.latest = this
  }

  open() {
    act(() => this.onopen?.())
  }

  send(name: string, data: unknown) {
    act(() => void this.dispatchEvent(new MessageEvent(name, { data: JSON.stringify(data) })))
  }

  fail() {
    this.readyState = FakeEventSource.CLOSED
    act(() => this.onerror?.())
  }

  close() {
    this.readyState = FakeEventSource.CLOSED
  }
}
