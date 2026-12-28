import { useState } from 'react';
import { useIdleSave } from './useIdleSave.js';

export default function IdleSaveForm({ saveNote }) {
  const [text, setText] = useState('');
  const [folder, setFolder] = useState('Inbox');

  // A new inline function on every render, and that is fine.
  useIdleSave(text, (idleText) => saveNote({ folder, text: idleText }));

  return (
    <section>
      <label>
        Folder
        <select value={folder} onChange={(e) => setFolder(e.target.value)}>
          <option>Inbox</option>
          <option>Work</option>
        </select>
      </label>
      <label>
        Note
        <textarea value={text} onChange={(e) => setText(e.target.value)} />
      </label>
    </section>
  );
}
