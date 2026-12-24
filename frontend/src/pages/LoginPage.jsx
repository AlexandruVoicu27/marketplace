import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'

export default function LoginPage() {
  const { user, loading, login } = useShop()
  const location = useLocation()
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  // already logged in (or just now): go back to the page that sent us here
  if (loading) return null
  if (user) return <Navigate to={location.state?.from ?? (user.role === 'ADMIN' ? '/admin' : '/')} replace />

  async function handleSubmit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setError('')
    setSaving(true)
    try {
      await login(form.get('email').trim(), form.get('password'))
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return (
    <main className="wrap page">
      <title>Log in | Marketplace</title>
      <div className="panel form-page">
        <h1>Log in</h1>
        <form className="form" onSubmit={handleSubmit}>
          <label>Email<input type="email" name="email" autoComplete="email" required /></label>
          <label>Password<input type="password" name="password" autoComplete="current-password" required /></label>
          {error && <p className="error" role="alert">{error}</p>}
          <button className="button" disabled={saving}>Log in</button>
        </form>
        <p>New here? <Link to="/register" state={location.state} className="text-link">Create an account</Link></p>
      </div>
    </main>
  )
}
