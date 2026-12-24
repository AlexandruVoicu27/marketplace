import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'

export default function RegisterPage() {
  const { user, loading, register } = useShop()
  const location = useLocation()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  if (loading) return null
  // "saving": we are logged in, but handleSubmit still has to choose the next page
  if (user && !saving) return <Navigate to="/" replace />

  async function handleSubmit(event) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const wantsToSell = data.get('wantsToSell') === 'on'
    setError('')
    setSaving(true)
    try {
      await register({
        fullName: data.get('fullName').trim(),
        email: data.get('email').trim(),
        password: data.get('password'),
        wantsToSell,
      })
      navigate(wantsToSell ? '/' : location.state?.from ?? '/', {
        replace: true,
        state: wantsToSell
          ? { notice: 'Your account is ready. You can sell as soon as the admin approves your request.' }
          : null,
      })
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  // the limits are the same as in RegisterRequest
  return (
    <main className="wrap page">
      <title>Create account | Marketplace</title>
      <div className="panel form-page">
        <h1>Create account</h1>
        <form className="form" onSubmit={handleSubmit}>
          <label>Full name<input name="fullName" autoComplete="name" maxLength={100} required /></label>
          <label>Email<input type="email" name="email" autoComplete="email" required /></label>
          <label>
            Password
            <input type="password" name="password" autoComplete="new-password" minLength={6} maxLength={72} required aria-describedby="password-help" />
            <span id="password-help" className="help">At least 6 characters</span>
          </label>
          <label className="checkbox"><input type="checkbox" name="wantsToSell" /> I also want to sell products</label>
          {error && <p className="error" role="alert">{error}</p>}
          <button className="button" disabled={saving}>Create account</button>
        </form>
        <p>Already have an account? <Link to="/login" state={location.state} className="text-link">Log in</Link></p>
      </div>
    </main>
  )
}
