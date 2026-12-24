import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import Letter from '../components/Letter.jsx'
import { useShop } from '../ShopContext.jsx'

// The page that opens from the link in the email: /verify-email?token=...
export default function VerifyEmailPage() {
  const { user } = useShop()
  const [params] = useSearchParams()
  const token = params.get('token')
  const [result, setResult] = useState(null)   // null = still asking the backend
  const [attempt, setAttempt] = useState(1)

  // opening the same link twice is fine, the backend answers the same
  useEffect(() => {
    if (!token) return
    let ignore = false
    api('/auth/verify-email', { method: 'POST', body: { token } })
      .then(() => !ignore && setResult({ ok: true }))
      .catch((error) => !ignore && setResult({ ok: false, error }))
    return () => { ignore = true }
  }, [token, attempt])

  function tryAgain() {
    setResult(null)
    setAttempt(attempt + 1)
  }

  // 400 = the link is wrong or too old; anything else = the server had a problem, the link may still be good
  const badLink = !token || result?.error?.status === 400

  return (
    <main className="wrap page">
      <title>Confirm your email | Marketplace</title>
      <div className="panel form-page email-page" aria-live="polite">
        <Letter confirmed={result?.ok} />
        {badLink ? (
          <>
            <h1>This link doesn't work</h1>
            <p>It's older than 24 hours, or you asked for a newer one. Open the newest email from us, or get a new link.</p>
            <Link to="/check-email" className="button">Get a new link</Link>
          </>
        ) : !result ? (
          <h1>Confirming your email…</h1>
        ) : result.ok ? (
          <>
            <h1>Your email is confirmed</h1>
            {user
              ? <Link to="/" className="button">Show all products</Link>
              : <><p>Your account is ready.</p><Link to="/login" className="button">Log in</Link></>}
          </>
        ) : (
          <>
            <h1>We couldn't confirm your email</h1>
            <p className="error">{result.error.message}</p>
            <button type="button" className="button" onClick={tryAgain}>Try again</button>
          </>
        )}
      </div>
    </main>
  )
}
