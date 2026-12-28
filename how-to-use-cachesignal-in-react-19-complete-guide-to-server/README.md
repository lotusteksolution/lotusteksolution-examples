# React 19 cacheSignal: Stop Fetching for Visitors Who Left

Use cacheSignal in React 19 Server Components to cancel fetches nobody is waiting for, and pair it with cache() without serving stale data.

Read the full tutorial: https://lotusteksolution.com/?p=683

## Run it

```bash
npm install && npm test
```

This is the complete, tested example project from the post.

## Project notes

# cacheSignal demo

A React Server Components app on Vite, built from the official `@vitejs/plugin-rsc` starter.

```sh
npm install
npm run api   # terminal 1: slow product API on port 4000
npm run dev   # terminal 2: the React app
npm test      # the tests
```

Open the app, close the tab before the reviews arrive, and watch the API terminal log `cancelled`.
