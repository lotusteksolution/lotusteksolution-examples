import { defineConfig } from 'vite';
import react, { reactCompilerPreset } from '@vitejs/plugin-react';
import babel from '@rolldown/plugin-babel';

export default defineConfig({
  plugins: [
    react(),
    // 'annotation' compiles only the components that opt in with 'use memo'.
    babel({ presets: [reactCompilerPreset({ compilationMode: 'annotation' })] }),
  ],
  test: {
    environment: 'jsdom',
    globals: true,
  },
});
