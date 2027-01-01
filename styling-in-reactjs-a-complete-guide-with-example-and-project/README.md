# Styling in ReactJS: Stop Your className Overrides Being Ignored

Style a React app with CSS Modules, a clean project structure and cascade layers, so your className overrides win in any import order.

Read the full tutorial: https://lotusteksolution.com/?p=244

## Run it

```bash
npm install && npm test
```

This is the complete, tested example project from the post.

## Project notes

# Styling in React: CSS Modules + cascade layers

- `npm install && npm run dev` starts the demo page.
- `npm test` runs the component tests and checks the CSS of a real production build.
- `npm run test:browser` checks the final colours in your installed Google Chrome.

`src/before/` holds the broken version, where the override is ignored.

`src/App.css`, `src/index.css`, `src/assets/` and `public/icons.svg` are unused leftovers of the Vite template.
You can delete them.
