import { marked } from "marked";

// No directive here: whoever imports this file decides where it runs.
export default function ProductGuide({ markdown }: { markdown: string }) {
  const html = marked.parse(markdown, { async: false });
  return <div dangerouslySetInnerHTML={{ __html: html }} />;
}
