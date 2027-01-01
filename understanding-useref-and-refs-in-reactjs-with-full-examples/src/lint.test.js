// @vitest-environment node
import { ESLint } from 'eslint';
import { expect, test } from 'vitest';

const eslint = new ESLint();

async function problems(pattern) {
  const results = await eslint.lintFiles(pattern);
  return results.flatMap((result) => result.messages.map((message) => message.ruleId));
}

test.each(['StaleCounter.jsx', 'RenderCounter.jsx', 'usePreviousRef.js'])(
  'react-hooks/refs catches broken/%s',
  async (file) => {
    expect(await problems(`src/broken/${file}`)).toContain('react-hooks/refs');
  },
);

test('the fixed files have no lint problems', async () => {
  expect(await problems('src/*.{js,jsx}')).toEqual([]);
});
