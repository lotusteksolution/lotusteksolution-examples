import { useEffect, useEffectEvent, useRef } from 'react';

export function useIdleSave(text, onSave, delayMs = 3000) {
  const lastSaved = useRef(text);

  const onIdle = useEffectEvent((idleText) => {
    onSave(idleText);
    lastSaved.current = idleText;
  });

  useEffect(() => {
    if (text === lastSaved.current) return;
    const id = setTimeout(() => onIdle(text), delayMs);
    return () => clearTimeout(id);
  }, [text, delayMs]);
}
