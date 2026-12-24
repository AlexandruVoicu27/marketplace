import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { formatAddress } from '../address.js'
import { api } from '../api.js'
import AddressForm, { readAddress } from '../components/AddressForm.jsx'
import OrderSummary from '../components/OrderSummary.jsx'
import ProductImage from '../components/ProductImage.jsx'
import { useShop } from '../ShopContext.jsx'
import { EmptyCart } from './CartPage.jsx'

export default function CheckoutPage() {
  const { user, cart, setCart } = useShop()
  const navigate = useNavigate()
  const addressForm = useRef(null)
  const [address, setAddress] = useState({ fullName: user.fullName.slice(0, 60) })
  const [editing, setEditing] = useState(true)   // true = the boxes, false = the finished address
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  // read the cart again, so the total is the one you will really pay
  useEffect(() => {
    if (user.role === 'ADMIN') return
    api('/cart').then(setCart).catch((e) => setError(e.message))
  }, [user.role, setCart])

  function saveAddress(newAddress) {
    setAddress(newAddress)
    setEditing(false)
  }

  async function placeOrder() {
    let finalAddress = address
    if (editing) {
      // the boxes are still open: the browser shows what is missing, if anything
      if (!addressForm.current.reportValidity()) return
      finalAddress = readAddress(addressForm.current)
      saveAddress(finalAddress)
    }
    setError('')
    setSaving(true)
    try {
      const order = await api('/orders/checkout', { method: 'POST', body: { address: finalAddress, paymentMethod: 'CASH_ON_DELIVERY' } })
      navigate('/orders', { state: { placedId: order.id } })
      setCart({ ...cart, items: [], totalItems: 0, total: 0 })   // the backend emptied it too
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  if (user.role === 'ADMIN') {
    return <main className="wrap page"><div className="panel empty"><p>The admin account can't buy products.</p></div></main>
  }
  if (!cart) return <main className="wrap page">{error && <p className="error" role="alert">{error}</p>}</main>
  if (cart.items.length === 0) return saving ? null : <EmptyCart />

  return (
    <main className="wrap page checkout">
      <title>Order details | Marketplace</title>
      <h1 className="page-title">Order details</h1>

      <Step number={1} title="Delivery">
        <div className="choices">
          <Choice name="delivery" label="Delivery by courier" checked />
          <Choice name="delivery" label="Personal pickup" note="Not available yet" disabled />
        </div>
        {editing ? (
          <>
            <h3>Where should we deliver?</h3>
            <AddressForm ref={addressForm} address={address} onSave={saveAddress} />
          </>
        ) : (
          <div className="address-card">
            <Person address={address} />
            <button type="button" className="button button-light" disabled={saving} onClick={() => setEditing(true)}>Change address</button>
          </div>
        )}
        <ul className="checkout-items" aria-label="Products in this order">
          {cart.items.map((item) => (
            <li key={item.id}>
              <div className="small-photo"><ProductImage src={item.imageUrl} /></div>
              <span>{item.quantity} × {item.productName}</span>
            </li>
          ))}
        </ul>
      </Step>

      <Step number={2} title="Billing">
        {editing
          ? <p>The invoice will have the same name and address as the delivery.</p>
          : <><p className="muted">Same as the delivery</p><Person address={address} /></>}
      </Step>

      <Step number={3} title="Payment">
        <div className="choices">
          <Choice name="payment" label="Cash on delivery" note="You pay the courier when the order arrives" checked />
          <Choice name="payment" label="Card online" note="Not available yet" disabled />
        </div>
      </Step>

      <section className="panel checkout-end">
        <div><OrderSummary cart={cart} /></div>
        <div className="checkout-buttons">
          {error && <p className="error" role="alert">{error}</p>}
          <button type="button" className="button" disabled={saving} onClick={placeOrder}>Place order</button>
          <Link to="/cart" className="text-link">Back to cart</Link>
        </div>
      </section>
    </main>
  )
}

function Step({ number, title, children }) {
  return (
    <section className="panel step">
      <h2><span className="step-number">{number}</span>{title}</h2>
      <div className="step-body">{children}</div>
    </section>
  )
}

// There is only one possible answer for now, so nothing has to be remembered
function Choice({ name, label, note, checked = false, disabled = false }) {
  return (
    <label className={disabled ? 'choice choice-disabled' : 'choice'}>
      <input type="radio" name={name} defaultChecked={checked} disabled={disabled} />
      <span><b>{label}</b>{note && <span className="muted">{note}</span>}</span>
    </label>
  )
}

function Person({ address }) {
  return (
    <p className="person">
      <b>{address.fullName}, {address.phone}</b>
      <span>{formatAddress(address)}</span>
    </p>
  )
}
