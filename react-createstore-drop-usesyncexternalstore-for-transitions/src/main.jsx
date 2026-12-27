import { createRoot } from 'react-dom/client';
import { BeforeCatalog, AfterCatalog } from './Catalog.jsx';
import { createExternalStore } from './externalStore.js';
import { createStore } from './transitionStore.js';

const before = createExternalStore('books');
const after = createStore('books');

createRoot(document.getElementById('root')).render(
  <main>
    <h2>useSyncExternalStore</h2>
    <BeforeCatalog store={before} />
    <h2>Transition store</h2>
    <AfterCatalog store={after} />
  </main>,
);
