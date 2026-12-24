import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { api } from '../api.js'
import Letter from '../components/Letter.jsx'
import { rememberSent, secondsToWait } from '../emailLink.js'
import { useShop } from '../ShopContext.jsx'

// After register, or when somebody logs in before opening the link.
// Without an email in the address state (for example after an expired link) it asks for one.
export default function CheckEmailPage() {
  const { user, loading } = useShop()
  const { state } = useLocation()
  const [email, setEmail] = useState(state?.email ?? '')
  const [wait, setWait] = useState(() => secondsToWait(email))
  const [sent, setSent] = useState(false)
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  // the countdown on the button
  useEffect(() => {
    if (wait === 0) return
    const timer = setTimeout(() => setWait(secondsToWait(email)), 1000)
    return () => clearTimeout(timer)
  }, [wait, email])

  if (loading) return null
  if (user) return <Navigate to="/" replace />   // logged in = already confirmed

  async function sendLink(address) {
    setError('')
    setSent(false)
    setSending(true)
    try {
      await api('/auth/resend-email', { method: 'POST', body: { email: address } })
      rememberSent(address)
      setEmail(address)
      setWait(secondsToWait(address))
      setSent(true)
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  if (!email) {
    return (
      <main className="wrap page">
        <title>Get a new link | Marketplace</title>
        <div className="panel form-page">
          <h1>Get a new link</h1>
          <form
            className="form"
            onSubmit={(event) => {
              event.preventDefault()
              sendLink(new FormData(event.currentTarget).get('email').trim())
            }}
          >
            <label>The email you registered with<input type="email" name="email" autoComplete="email" required /></label>
            {error && <p className="error" role="alert">{error}</p>}
            <button className="button" disabled={sending}>{sending ? 'Sending…' : 'Send link'}</button>
          </form>
          <p>Already confirmed? <Link to="/login" className="text-link">Log in</Link></p>
        </div>
      </main>
    )
  }

  return (
    <main className="wrap page">
      <title>Check your email | Marketplace</title>
      <div className="panel form-page email-page">
        <Letter to={email} />
        <h1>Check your email</h1>
        <p>Open the link we sent to <b>{email}</b> to confirm your account. After that you can log in.</p>
        {state?.wantsToSell && <p>You can start selling as soon as the admin approves your request.</p>}
        <p className="muted">The link works for 24 hours. If you can't find the email, look in Spam.</p>
        {error && <p className="error" role="alert">{error}</p>}
        <p className="email-sent" role="status">{sent && 'Sent. Only the link in the newest email works.'}</p>
        <button type="button" className="button button-light" disabled={sending || wait > 0} onClick={() => sendLink(email)}>
          {sending ? 'Sending…' : wait > 0 ? `Send again in ${wait} s` : 'Send again'}
        </button>
        <p className="email-links">
          <Link to="/login" state={{ from: state?.from }} className="text-link">Log in</Link>
          <Link to="/register" className="text-link">Use another email</Link>
        </p>
      </div>
    </main>
  )
}
