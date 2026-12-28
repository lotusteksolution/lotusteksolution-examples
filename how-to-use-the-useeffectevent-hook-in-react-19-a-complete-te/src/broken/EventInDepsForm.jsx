import { useEffect, useEffectEvent, useState } from 'react';

export default function EventInDepsForm({ saveDraft }) {
  const [text, setText] = useState('');
  const [saves, setSaves] = useState(0);

  const onIdle = useEffectEvent(() => {
    saveDraft(text);
    setSaves((n) => n + 1);
  });

  useEffect(() => {
    const id = setTimeout(() => onIdle(), 3000);
    return () => clearTimeout(id);
  }, [onIdle]); // Bug: onIdle is a new function on every render

  return (
    <>
      <textarea value={text} onChange={(e) => setText(e.target.value)} />
      <p>Saves: {saves}</p>
    </>
  );
}
