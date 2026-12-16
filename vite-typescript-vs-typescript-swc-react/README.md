# Vite TypeScript vs TypeScript + SWC: How to Choose for React

See what the SWC option really changes in a Vite React project, why type checking stays the same, and which plugin to use on Vite 8.

Read the full tutorial: https://lotusteksolution.com/?p=781

## Run it

```bash
npm install && npm test
```

This is the complete, tested example project from the post.

## Project notes

# plugin-react vs plugin-react-swc

One React + TypeScript app with two Vite configs, so the two plugins can be compared.

- `npm run dev` uses `@vitejs/plugin-react` (Oxc)
- `npm run dev:swc` uses `@vitejs/plugin-react-swc` (SWC)
- `npm test` compares what both plugins do in development and in a production build

`fixtures/BrokenCart.tsx` contains a type error on purpose. It is not part of the app.
