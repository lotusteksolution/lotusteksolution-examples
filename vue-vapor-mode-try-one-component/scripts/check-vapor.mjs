// Lists code that Vapor Mode does not support.
// Usage: node scripts/check-vapor.mjs <file or folder> [more files or folders]
import { readdirSync, readFileSync, statSync } from 'node:fs'
import { join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'
import { parse } from 'vue/compiler-sfc'

const BUILT_IN = new Set(
  'bind on if else else-if for show model slot text html once memo pre cloak'.split(' '),
)
const TEMPLATE_GLOBALS = new Set(['$event', '$attrs', '$slots', '$props', '$emit'])

function checkScript(code, startLine, report) {
  const patterns = [
    [/\bgetCurrentInstance\s*\(/g, 'getCurrentInstance() returns null in Vapor'],
    [/\bglobalProperties\b/g, 'globalProperties do not reach Vapor components'],
    [/\bslots\.\w+\s*(\?\.)?\(/g, 'use renderSlot(): Vapor slot content is one opaque vnode'],
    [/\.\$el\b/g, '$el can be undefined on a ref to a Vapor component'],
  ]
  for (const [pattern, message] of patterns) {
    for (const match of code.matchAll(pattern)) {
      report(startLine + code.slice(0, match.index).split('\n').length - 1, message)
    }
  }
}

function checkTemplate(node, script, report) {
  const checkExpression = (exp) => {
    for (const [name] of (exp?.loc.source ?? '').matchAll(/(?<![\w.$])\$[a-zA-Z]\w*/g)) {
      if (!TEMPLATE_GLOBALS.has(name) && !script.includes(name)) {
        report(exp.loc.start.line, `${name} looks like a global property`)
      }
    }
  }
  if (node.type === 5) checkExpression(node.content) // {{ interpolation }}
  for (const prop of node.props ?? []) {
    if (prop.type !== 7) continue // 7 = directive, anything else is a plain attribute
    const line = prop.loc.start.line
    if (prop.name === 'on' && prop.arg?.content?.startsWith('vue:')) {
      report(line, `@${prop.arg.content} is ignored in Vapor`)
    } else if (prop.name === 'memo') {
      report(line, 'v-memo is ignored in Vapor')
    } else if (!BUILT_IN.has(prop.name)) {
      report(line, `v-${prop.name} must be a function directive, not an object with hooks`)
    }
    checkExpression(prop.exp)
  }
  for (const child of node.children ?? []) checkTemplate(child, script, report)
}

export function checkSource(source, filename) {
  const found = []
  const report = (line, message) => found.push({ line, message })

  if (!filename.endsWith('.vue')) {
    checkScript(source, 1, report)
    return found
  }
  const { script, scriptSetup, template } = parse(source, { filename }).descriptor
  if (script && !scriptSetup) {
    report(script.loc.start.line, 'no <script setup>: Options API is not supported')
  }
  for (const block of [script, scriptSetup]) {
    if (block) checkScript(block.content, block.loc.start.line, report)
  }
  const code = (script?.content ?? '') + (scriptSetup?.content ?? '')
  if (template?.ast) checkTemplate(template.ast, code, report)
  return found.sort((a, b) => a.line - b.line)
}

function listFiles(path) {
  if (statSync(path).isFile()) return [path]
  return readdirSync(path, { recursive: true })
    .filter((name) => /\.(vue|js|ts)$/.test(name) && !name.includes('node_modules'))
    .map((name) => join(path, name))
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  let total = 0
  for (const file of process.argv.slice(2).flatMap(listFiles)) {
    for (const { line, message } of checkSource(readFileSync(file, 'utf8'), file)) {
      console.log(`${file}:${line}  ${message}`)
      total++
    }
  }
  console.log(total ? `${total} thing(s) to fix before adding vapor` : 'No known blockers found')
  process.exitCode = total ? 1 : 0
}
