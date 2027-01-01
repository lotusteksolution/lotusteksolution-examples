import reactHooks from 'eslint-plugin-react-hooks';

export default [
  {
    files: ['src/**/*.{js,jsx}'],
    // These files are wrong on purpose: the tests use them to show each bug.
    ignores: ['src/broken/**'],
    languageOptions: {
      parserOptions: { ecmaFeatures: { jsx: true } },
    },
    ...reactHooks.configs.flat.recommended,
  },
];
