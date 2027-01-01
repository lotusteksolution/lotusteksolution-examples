import { useContext } from 'react';
import { LocaleContext } from '../LocaleContext.js';
import Price from '../Price.jsx';

export default function LocaleAboveProvider() {
  // Reads the provider ABOVE this component, not the one it returns below.
  const locale = useContext(LocaleContext);

  return (
    <LocaleContext value="de-DE">
      <p>Parent sees {locale}</p>
      <Price cents={2900} />
    </LocaleContext>
  );
}
