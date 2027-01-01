import { useEffect, useState } from 'react';

// Do not copy: three unrelated jobs share one dependency array.
export default function OneBigEffect({ userId }) {
  const [user, setUser] = useState(null);
  const [width, setWidth] = useState(window.innerWidth);
  const [theme, setTheme] = useState('light');

  useEffect(() => {
    fetch(`https://jsonplaceholder.typicode.com/users/${userId}`)
      .then((response) => response.json())
      .then(setUser);

    const handleResize = () => setWidth(window.innerWidth);
    window.addEventListener('resize', handleResize);

    localStorage.setItem('app-theme', theme);

    return () => window.removeEventListener('resize', handleResize);
  }, [userId, theme]);

  return (
    <div>
      <p>{user ? user.name : 'Loading...'}</p>
      <p>{width}px</p>
      <button onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}>
        Theme: {theme}
      </button>
    </div>
  );
}
