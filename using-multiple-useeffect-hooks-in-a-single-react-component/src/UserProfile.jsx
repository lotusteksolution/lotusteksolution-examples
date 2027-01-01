import { useEffect, useState } from 'react';
import ProfileCard from './ProfileCard.jsx';

export default function UserProfile({ userId }) {
  const [result, setResult] = useState({ userId: null, user: null, error: null });
  const [width, setWidth] = useState(() => window.innerWidth);
  const [theme, setTheme] = useState(() =>
    localStorage.getItem('app-theme') === 'dark' ? 'dark' : 'light',
  );

  // 1. Keep the loaded user in step with userId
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

  // 2. Keep width in step with the browser window
  useEffect(() => {
    const handleResize = () => setWidth(window.innerWidth);
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, []);

  // 3. Keep the page and localStorage in step with theme
  useEffect(() => {
    document.documentElement.dataset.bsTheme = theme;
    localStorage.setItem('app-theme', theme);
  }, [theme]);

  // Worked out during render: no state, no effect
  const loading = result.userId !== userId;
  const layout = width < 768 ? 'compact' : 'wide';

  return (
    <ProfileCard
      user={loading ? null : result.user}
      error={loading ? null : result.error}
      layout={layout}
      width={width}
      theme={theme}
      onToggleTheme={() => setTheme((t) => (t === 'light' ? 'dark' : 'light'))}
    />
  );
}
