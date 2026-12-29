import { defineConfig } from 'vitest/config';
import react, { reactCompilerPreset } from '@vitejs/plugin-react';
import babel from '@rolldown/plugin-babel';

const plain = () => [react()];
const withCompiler = () => [react(), babel({ presets: [reactCompilerPreset()] })];

export default defineConfig(({ mode }) => ({
  plugins: mode === 'compiler' ? withCompiler() : plain(),
  test: {
    // Run the same tests twice: once as written, once through React Compiler.
    projects: [
      {
        extends: false,
        plugins: plain(),
        test: { name: 'plain', environment: 'jsdom', provide: { compiler: false } },
      },
      {
        extends: false,
        plugins: withCompiler(),
        test: { name: 'compiler', environment: 'jsdom', provide: { compiler: true } },
      },
    ],
  },
}));
