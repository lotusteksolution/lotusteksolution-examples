import { useEffect, useRef } from 'react';

export function usePreviousRef(value) {
  const ref = useRef(null);

  useEffect(() => {
    ref.current = value;
  });

  return ref.current;
}
