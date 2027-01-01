// @vitest-environment node
import { Linter } from 'eslint';
import { expect, test } from 'vitest';
import config from '../eslint.config.js';

test('the React lint rules reject setLoading(true) inside an effect', () => {
  const code = `
    import { useEffect, useState } from 'react';
    export function useData(url) {
      const [loading, setLoading] = useState(false);
      useEffect(() => {
        setLoading(true);
        fetch(url).finally(() => setLoading(false));
      }, [url]);
      return loading;
    }
  `;
  const messages = new Linter().verify(code, config, 'src/useData.js');
  expect(messages.map((m) => m.ruleId)).toEqual(['react-hooks/set-state-in-effect']);
});
