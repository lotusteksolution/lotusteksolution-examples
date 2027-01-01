import { useRef, useState } from 'react';
import { Button } from 'react-bootstrap';
import { TextField } from './TextField.jsx';

export function SearchForm() {
  const [query, setQuery] = useState('');
  const inputRef = useRef(null);

  function handleClear() {
    setQuery('');
    inputRef.current.focus();
  }

  return (
    <>
      <TextField
        label="Search"
        ref={inputRef}
        value={query}
        onChange={(event) => setQuery(event.target.value)}
      />
      <Button onClick={handleClear}>Clear and focus</Button>
    </>
  );
}
