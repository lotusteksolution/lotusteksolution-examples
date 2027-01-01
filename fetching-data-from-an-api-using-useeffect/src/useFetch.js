import { useEffect, useState } from 'react';
import { fetchJson } from './fetchJson.js';

export function useFetch(url) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState({ key: null, data: null, error: null });
  const key = `${attempt}:${url}`;

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;

    async function load() {
      try {
        const data = await fetchJson(url, signal);
        if (!signal.aborted) setResult({ key, data, error: null });
      } catch (error) {
        if (!signal.aborted) setResult({ key, data: null, error });
      }
    }

    load();
    return () => controller.abort();
  }, [url, key]);

  // A result for another key is out of date, so we are still loading.
  const loading = result.key !== key;

  return {
    data: loading ? null : result.data,
    error: loading ? null : result.error,
    loading,
    retry: () => setAttempt((n) => n + 1),
  };
}
