import { createContext, useState } from 'react';
import { loadCurrentUser } from './api.js';

export const CurrentUserContext = createContext(null);

export function CurrentUserProvider({ children }) {
  const [currentUserPromise] = useState(() => loadCurrentUser());

  return (
    <CurrentUserContext value={currentUserPromise}>{children}</CurrentUserContext>
  );
}
