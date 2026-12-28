export default function FeatureCard({ title, children }) {
  return (
    <article className="rounded-xl border border-gray-200 bg-white p-6 shadow-sm dark:border-gray-700 dark:bg-gray-800">
      <h3 className="mb-2 text-lg font-semibold">{title}</h3>
      <p className="text-gray-600 dark:text-gray-300">{children}</p>
    </article>
  )
}
