import { useEffect, useState } from 'react';

// Do not copy: both components lose the saved theme.
export function SaveOnly() {
  const [theme] = useState('light');

  useEffect(() => {
    localStorage.setItem('app-theme', theme);
  }, [theme]);

  return <p>Theme: {theme}</p>;
}

export function LoadThenSave() {
  const [theme, setTheme] = useState('light');

  useEffect(() => {
    const saved = localStorage.getItem('app-theme');
    if (saved) setTheme(saved);
  }, []);

  useEffect(() => {
    localStorage.setItem('app-theme', theme);
  }, [theme]);

  return <p>Theme: {theme}</p>;
}
