import babel from '@rolldown/plugin-babel';
import react, { reactCompilerPreset } from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

const shared = {
  environment: 'jsdom',
  setupFiles: './tests/setup.js',
};

// The same tests run twice: once with plain React, once with React Compiler.
export default defineConfig({
  test: {
    projects: [
      {
        plugins: [react()],
        test: {
          ...shared,
          name: 'plain',
          include: ['tests/*.test.jsx'],
        },
      },
      {
        plugins: [react(), babel({ presets: [reactCompilerPreset()] })],
        test: {
          ...shared,
          name: 'compiler',
          include: ['tests/*.test.jsx', 'tests/compiler/*.test.jsx'],
        },
      },
    ],
  },
});
