import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";

// bun compile only embeds code and static imports. These patterns either read
// files at runtime, generate code from strings, or replace built-in methods.
const forbidden: Array<[RegExp, string]> = [
  [/readFileSync\(|readFile\(|Bun\.file\(/, "reads a file at runtime (embed it with an import or --asset)"],
  [/\beval\(|new Function\(/, "generates code from strings"],
  [/\b(?:Array|Object|String|Promise|JSON|Function)(?:\.prototype)?\.\w+\s*=[^=]/, "replaces a built-in method"],
  [/from\s+["']dotenv/, "expects a .env file the binary will not read"],
];

function sourceFiles(dir: string): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const path = join(dir, entry.name);
    if (entry.isDirectory()) return sourceFiles(path);
    return path.endsWith(".ts") ? [path] : [];
  });
}

describe("source is ready for bun compile", () => {
  const files = sourceFiles(join(import.meta.dirname, "..", "src"));

  it("finds the source files", () => {
    expect(files.length).toBeGreaterThan(0);
  });

  it.each(files)("%s avoids patterns the compiler cannot handle", (file) => {
    const code = readFileSync(file, "utf8")
      .split("\n")
      .filter((line) => !line.trim().startsWith("//"))
      .join("\n");
    const problems = forbidden.filter(([pattern]) => pattern.test(code)).map(([, why]) => why);
    expect(problems).toEqual([]);
  });

  it("flags a package that patches a built-in", () => {
    const patched = "JSON.stringify = (v) => fastStringify(v);";
    expect(forbidden[2][0].test(patched)).toBe(true);
  });
});
