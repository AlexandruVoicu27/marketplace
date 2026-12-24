import { Link } from 'react-router-dom'

export default function NotFoundPage() {
  return (
    <main className="wrap page">
      <title>Page not found | Marketplace</title>
      <div className="panel empty">
        <p>This page doesn't exist.</p>
        <Link to="/" className="button">Show all products</Link>
      </div>
    </main>
  )
}
