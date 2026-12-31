import { useContext } from 'react';

export function useRequiredContext(Context, hookName, providerName) {
  const value = useContext(Context);

  if (value === null) {
    throw new Error(`${hookName} must be used inside <${providerName}>`);
  }

  return value;
}
