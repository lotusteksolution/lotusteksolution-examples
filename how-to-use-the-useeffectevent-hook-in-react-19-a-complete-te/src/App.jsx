import AutoSaveForm from './AutoSaveForm.jsx';
import IdleSaveForm from './IdleSaveForm.jsx';

export default function App() {
  return (
    <main>
      <h1>Auto-save with useEffectEvent</h1>
      <AutoSaveForm saveDraft={(text) => localStorage.setItem('draft', text)} />
      <IdleSaveForm
        saveNote={(note) => localStorage.setItem('note', JSON.stringify(note))}
      />
    </main>
  );
}
