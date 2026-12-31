// Stands in for a real row full of badges, icons and formatting: about 0.1 ms of work.
export function simulateSlowRow() {
  const end = performance.now() + 0.1;
  while (performance.now() < end) {
    // keep the main thread busy
  }
}
