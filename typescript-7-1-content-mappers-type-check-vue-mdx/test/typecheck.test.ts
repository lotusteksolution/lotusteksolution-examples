// @vitest-environment node
import { spawnSync } from "node:child_process";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";

const root = resolve(import.meta.dirname, "..");
const tscBin = resolve(root, "node_modules/typescript/bin/tsc");

function tsc(project: string, ...flags: string[]) {
  const result = spawnSync(process.execPath, [tscBin, "-p", project, "--pretty", "false", ...flags], {
    cwd: root,
    encoding: "utf8",
  });
  return { code: result.status, output: (result.stdout + result.stderr).trim() };
}

describe("tsc --runExternalCode with content mappers", () => {
  it("passes on the real app (MDX + Vue + TSX)", () => {
    const { code, output } = tsc("tsconfig.json", "--runExternalCode");
    expect(output).not.toMatch(/error TS/);
    expect(code).toBe(0);
  });

  it("reports the bad prop inside the .mdx file", () => {
    const { code, output } = tsc("fixtures/broken/tsconfig.json", "--runExternalCode");
    expect(code).not.toBe(0);
    expect(output).toMatch(/pricing\.mdx\(\d+,\d+\): error TS2322: .*"danger"/);
  });

  it("reports the bad props inside the .vue template", () => {
    const { code, output } = tsc("fixtures/broken/tsconfig.json", "--runExternalCode");
    expect(code).not.toBe(0);
    expect(output).toMatch(/Total\.vue\(\d+,\d+\): error TS2322: .*string.*number/);
    expect(output).toMatch(/Total\.vue\(\d+,\d+\): error TS2322: .*"GBP"/);
  });

  it("cannot resolve a mapped file imported without its extension", () => {
    const { output } = tsc("fixtures/broken/tsconfig.json", "--runExternalCode");
    expect(output).toMatch(/no-ext\.ts\(\d+,\d+\): error TS2307: Cannot find module '\.\/Total'/);
  });

  it("refuses to run mappers without --runExternalCode", () => {
    const { code, output } = tsc("tsconfig.json");
    expect(code).not.toBe(0);
    expect(output).toMatch(/error TS18068: Content mappers require the '--runExternalCode'/);
  });

  it("the old declare-module shim lets the same bugs through", () => {
    const { code, output } = tsc("fixtures/shim/tsconfig.json");
    expect(output).not.toMatch(/error TS/);
    expect(code).toBe(0);
  });
});
