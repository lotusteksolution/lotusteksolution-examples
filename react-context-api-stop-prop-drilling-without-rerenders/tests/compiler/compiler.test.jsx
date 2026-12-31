import { expect, test } from 'vitest';
import { OneBigCartProvider } from '../../src/examples/OneBigCart.jsx';

// Guards the "compiler" project: if the plugin stopped running, the re-render
// tests would still pass and prove nothing.
test('React Compiler really compiled the examples', () => {
  expect(OneBigCartProvider.toString()).toMatch(/\$\[0\]/);
});
