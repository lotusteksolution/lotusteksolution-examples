import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import Counter from './Counter.jsx';
import ForgetfulForm from './ForgetfulForm.jsx';
import SignupForm from './SignupForm.jsx';

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <h1>useActionState demo</h1>
    <h2>Loses your input</h2>
    <ForgetfulForm />
    <h2>Keeps your input</h2>
    <SignupForm />
    <Counter />
  </StrictMode>,
);
