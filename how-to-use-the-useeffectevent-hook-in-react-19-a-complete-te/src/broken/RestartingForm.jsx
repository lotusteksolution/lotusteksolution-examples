import { useEffect, useState } from 'react';

export default function RestartingForm({ saveDraft }) {
  const [text, setText] = useState('');

  useEffect(() => {
    const id = setInterval(() => saveDraft(text), 3000);
    return () => clearInterval(id);
  }, [text, saveDraft]); // Bug: every keystroke restarts the 3 seconds

  return (
    <textarea value={text} onChange={(e) => setText(e.target.value)} />
  );
}
