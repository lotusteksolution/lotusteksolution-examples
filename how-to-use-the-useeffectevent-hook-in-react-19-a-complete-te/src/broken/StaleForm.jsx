import { useEffect, useState } from 'react';

export default function StaleForm({ saveDraft }) {
  const [text, setText] = useState('');

  useEffect(() => {
    const id = setInterval(() => saveDraft(text), 3000);
    return () => clearInterval(id);
  }, []); // Bug: text is '' forever in here

  return (
    <textarea value={text} onChange={(e) => setText(e.target.value)} />
  );
}
