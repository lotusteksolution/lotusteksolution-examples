// @vitest-environment node
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { expect, test } from 'vitest';

const post = new URL('../../post.html', import.meta.url);

// Every code block in the article must exist, word for word, in this project.
test.skipIf(!existsSync(post))('article snippets match the project files', () => {
  const src = new URL('./', import.meta.url);
  const files = readdirSync(src).map((f) => readFileSync(new URL(f, src), 'utf8'));
  files.push(readFileSync(new URL('../vite.config.js', import.meta.url), 'utf8'));

  const blocks = [...readFileSync(post, 'utf8').matchAll(/<pre><code class="language-jsx">([\s\S]*?)<\/code><\/pre>/g)];
  expect(blocks.length).toBeGreaterThan(0);
  for (const [, html] of blocks) {
    const code = html.replaceAll('&lt;', '<').replaceAll('&gt;', '>').replaceAll('&amp;', '&');
    expect(files.some((f) => f.includes(code)), code).toBe(true);
  }
});
