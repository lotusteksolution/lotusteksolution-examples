import { useEffect, useEffectEvent, useRef, useState } from 'react';

export default function AutoSaveForm({ saveDraft, everyMs = 3000 }) {
  const [text, setText] = useState('');
  const [status, setStatus] = useState('Nothing saved yet');
  const lastSaved = useRef('');

  // Not reactive: always sees the text and saveDraft of the latest render.
  const onTick = useEffectEvent(() => {
    if (text === lastSaved.current) return;
    saveDraft(text);
    lastSaved.current = text;
    setStatus('Draft saved at ' + new Date().toLocaleTimeString());
  });

  // Reactive: the timer restarts only when everyMs changes.
  useEffect(() => {
    const id = setInterval(() => onTick(), everyMs);
    return () => clearInterval(id);
  }, [everyMs]);

  return (
    <section>
      <label>
        Draft
        <textarea
          rows={5}
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
      </label>
      <p role="status">{status}</p>
    </section>
  );
}
