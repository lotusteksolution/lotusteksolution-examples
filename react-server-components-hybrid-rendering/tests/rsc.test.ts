import { readFileSync } from "node:fs";
import { gzipSync } from "node:zlib";
import { beforeAll, expect, test } from "vitest";
import { baseUrl } from "./build-and-start";

type LoadedPage = { html: string; js: string; gzipKb: number };

async function load(path: string): Promise<LoadedPage> {
  const html = await (await fetch(baseUrl + path)).text();
  const tags = (html.match(/<script[^>]+src="[^"]+"[^>]*>/g) ?? []).filter((tag) => !/nomodule/i.test(tag));
  const urls = new Set(tags.map((tag) => tag.match(/src="([^"]+)"/)![1]));
  const files = await Promise.all([...urls].map(async (url) => (await fetch(baseUrl + url)).text()));
  const bytes = files.reduce((sum, file) => sum + gzipSync(file).length, 0);
  return { html, js: files.join("\n"), gzipKb: bytes / 1024 };
}

let before: LoadedPage;
let after: LoadedPage;

beforeAll(async () => {
  before = await load("/before");
  after = await load("/");
  console.log(`JS gzipped: before ${before.gzipKb.toFixed(1)} KB, after ${after.gzipKb.toFixed(1)} KB`);
});

const markedCode = "blockquote"; // a token name that only the Markdown parser uses

test("importing ProductGuide from a client file ships marked to the browser", () => {
  expect(before.js).toContain(markedCode);
});

test("passing ProductGuide as children keeps marked on the server", () => {
  expect(after.html).toContain("<strong>USB-C</strong>");
  expect(after.js).not.toContain(markedCode);
  expect(before.gzipKb - after.gzipKb).toBeGreaterThan(5);
});

test("a whole object passed to a client component leaks its private fields", () => {
  expect(before.html).toContain("41.37");
  expect(after.html).not.toContain("41.37");
});

test("the static shell has products, and the live stock is streamed per request", () => {
  const shell = readFileSync(".next/server/app/index.html", "utf8");
  expect(shell).toContain("Mechanical keyboard");
  expect(shell).toContain("Checking stock");
  expect(shell).not.toContain("12 in stock");
  expect(after.html).toContain("12 in stock");
});
