// Broken on purpose: Tailwind never sees the finished class name.
export default function BrokenButton({ color, children }) {
  return <button className={`bg-${color}-600 text-white`}>{children}</button>
}
