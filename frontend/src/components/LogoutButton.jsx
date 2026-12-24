import { useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { count } from '../format.js'
import { useShop } from '../ShopContext.jsx'

// "Log out" in the header. Asks first, in a window above the page (<dialog>; Esc closes it)
export default function LogoutButton() {
  const { cart, logout } = useShop()
  const navigate = useNavigate()
  const dialog = useRef(null)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  function open() {
    setError('')
    dialog.current.showModal()
  }

  async function handleLogout() {
    setError('')
    setSaving(true)
    navigate('/')   // first leave pages like /orders, which would send a guest to the login page
    try {
      await logout()   // the user is gone, so this button and its window disappear too
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return (
    <>
      <button type="button" className="link-button" onClick={open}>Log out</button>
      <dialog ref={dialog} className="dialog" aria-labelledby="logout-title" closedby="any">
        <h2 id="logout-title">Log out?</h2>
        <p>
          {cart?.totalItems > 0
            ? `Your cart is saved, with ${count(cart.totalItems, 'item')} in it. You'll find it when you log in again.`
            : "You'll need your email and password to log in again."}
        </p>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="dialog-buttons">
          <button type="button" className="button button-light" disabled={saving} onClick={() => dialog.current.close()}>Stay logged in</button>
          <button type="button" className="button" disabled={saving} onClick={handleLogout}>Log out</button>
        </div>
      </dialog>
    </>
  )
}
