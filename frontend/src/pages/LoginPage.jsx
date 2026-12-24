import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'

export default function LoginPage() {
  const { user, loading, login } = useShop()
  const location = useLocation()
  const [error, setError] = useState('')
  const [unconfirmed, setUnconfirmed] = useState('')   // the email that still has to be confirmed
  const [saving, setSaving] = useState(false)

  // already logged in (or just now): go back to the page that sent us here
  if (loading) return null
  if (user) return <Navigate to={location.state?.from ?? (user.role === 'ADMIN' ? '/admin' : '/')} replace />

  async function handleSubmit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const email = form.get('email').trim()
    setError('')
    setUnconfirmed('')
    setSaving(true)
    try {
      await login(email, form.get('password'))
    } catch (e) {
      setError(e.message)
      // a blocked account is 403 too, so the message (from AuthService) tells them apart
      if (e.status === 403 && e.message.startsWith('Confirm your email')) setUnconfirmed(email)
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
          {error && (
            <p className="error" role="alert">
              {error}{' '}
              {unconfirmed && <Link to="/check-email" state={{ email: unconfirmed, from: location.state?.from }} className="error-link">Didn't get it?</Link>}
            </p>
          )}
          <button className="button" disabled={saving}>Log in</button>
        </form>
        <p>New here? <Link to="/register" state={location.state} className="text-link">Create an account</Link></p>
      </div>
    </main>
  )
}
