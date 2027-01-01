import { useEffect, useState, useSyncExternalStore } from 'react';

export function useUser(userId) {
  const [result, setResult] = useState({ userId: null, user: null, error: null });

  useEffect(() => {
    const controller = new AbortController();

    async function loadUser() {
      try {
        const response = await fetch(
          `https://jsonplaceholder.typicode.com/users/${userId}`,
          { signal: controller.signal },
        );
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const user = await response.json();
        setResult({ userId, user, error: null });
      } catch (error) {
        if (controller.signal.aborted) return;
        setResult({ userId, user: null, error: error.message });
      }
    }

    loadUser();
    return () => controller.abort();
  }, [userId]);

  const loading = result.userId !== userId;
  return loading ? { user: null, error: null } : result;
}

function subscribeToResize(callback) {
  window.addEventListener('resize', callback);
  return () => window.removeEventListener('resize', callback);
}

export function useWindowWidth() {
  return useSyncExternalStore(subscribeToResize, () => window.innerWidth);
}

export function useSavedTheme() {
  const [theme, setTheme] = useState(() =>
    localStorage.getItem('app-theme') === 'dark' ? 'dark' : 'light',
  );

  useEffect(() => {
    document.documentElement.dataset.bsTheme = theme;
    localStorage.setItem('app-theme', theme);
  }, [theme]);

  const toggleTheme = () => setTheme((t) => (t === 'light' ? 'dark' : 'light'));
  return [theme, toggleTheme];
}
