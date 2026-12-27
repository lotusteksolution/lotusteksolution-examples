import { startTransition, useEffect, useState } from 'react';

// The "after" version: same shape as React's experimental unstable_createStore
// (createStore(initialValue, reducer?) and store.update), built on React state
// so every update can run as a transition today.
export function createStore(initialValue, reducer) {
  let value = initialValue;
  const setters = new Set();
  return {
    get: () => value,
    update(actionOrValue) {
      // Like the PR: the reducer runs synchronously inside update.
      value = reducer ? reducer(value, actionOrValue) : actionOrValue;
      const next = value;
      // Like the PR: updates are transitions by default.
      startTransition(() => {
        setters.forEach((setValue) => setValue(next));
      });
    },
    subscribe(setValue) {
      setters.add(setValue);
      return () => setters.delete(setValue);
    },
  };
}

// Stand-in for use(store). Swap it for use(store) once createStore ships.
export function useStore(store) {
  const [value, setValue] = useState(store.get);
  useEffect(() => {
    const unsubscribe = store.subscribe(setValue);
    // Catch an update that happened between render and this effect.
    setValue(store.get());
    return unsubscribe;
  }, [store]);
  return value;
}
