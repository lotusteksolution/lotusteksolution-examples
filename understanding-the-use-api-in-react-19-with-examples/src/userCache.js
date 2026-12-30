import { loadUser } from './api.js';

const cache = new Map();

export function getUser(id) {
  if (!cache.has(id)) {
    const promise = loadUser(id);
    cache.set(id, promise);
    // Don't keep a failed request: the next getUser(id) should try again.
    promise.catch(() => {
      if (cache.get(id) === promise) cache.delete(id);
    });
  }
  return cache.get(id);
}

export function refreshUser(id) {
  cache.delete(id);
  return getUser(id);
}

export function clearUsers() {
  cache.clear();
}
