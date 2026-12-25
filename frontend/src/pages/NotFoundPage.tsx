import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-3 bg-bg px-6 text-center text-fg">
      <p className="text-5xl font-bold text-brand">404</p>
      <p className="text-muted">This page does not exist.</p>
      <Link to="/" className="font-semibold text-brand hover:underline">
        Go to the start page
      </Link>
    </div>
  )
}