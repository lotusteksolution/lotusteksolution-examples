const DATA = {
  books: ['Refactoring', 'The Pragmatic Programmer'],
  games: ['Chess set', 'Go board'],
  music: ['Vinyl player', 'Headphones'],
};

function fakeFetch(category) {
  return new Promise((resolve) => {
    setTimeout(() => resolve(DATA[category]), 800);
  });
}

let fetcher = fakeFetch;
const cache = new Map();

// Tests swap in their own fetcher so they control when data arrives.
export function setProductFetcher(nextFetcher) {
  fetcher = nextFetcher;
  cache.clear();
}

// use() needs the same promise on every render, so cache it per category.
export function getProducts(category) {
  if (!cache.has(category)) {
    cache.set(category, fetcher(category));
  }
  return cache.get(category);
}

export const CATEGORIES = Object.keys(DATA);
