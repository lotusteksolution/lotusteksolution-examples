import { useSyncExternalStore } from 'react';

// The "before" version: a classic external store read with useSyncExternalStore.
export function createExternalStore(initialValue) {
  let value = initialValue;
  const listeners = new Set();
  return {
    get: () => value,
    set(next) {
      value = next;
      listeners.forEach((listener) => listener());
    },
    subscribe(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

export function useExternalStore(store) {
  return useSyncExternalStore(store.subscribe, store.get, store.get);
}
