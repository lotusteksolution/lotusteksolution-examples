import { createContext, useEffect, useMemo, useState } from 'react';
import { useRequiredContext } from './useRequiredContext.js';

const ThemeContext = createContext(null);

export function ThemeProvider({ children }) {
  const [theme, setTheme] = useState('light');

  // Bootstrap 5.3 switches every component's colors from this attribute.
  useEffect(() => {
    document.documentElement.dataset.bsTheme = theme;
  }, [theme]);

  const value = useMemo(
    () => ({
      theme,
      toggleTheme: () =>
        setTheme((current) => (current === 'light' ? 'dark' : 'light')),
    }),
    [theme]
  );

  return <ThemeContext value={value}>{children}</ThemeContext>;
}

export const useTheme = () =>
  useRequiredContext(ThemeContext, 'useTheme', 'ThemeProvider');
