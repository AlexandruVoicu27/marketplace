import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import OrderSummary from '../components/OrderSummary.jsx'
import Price from '../components/Price.jsx'
import ProductImage from '../components/ProductImage.jsx'
import QuantityPicker from '../components/QuantityPicker.jsx'
import { formatLei } from '../format.js'
import { useShop } from '../ShopContext.jsx'

export default function CartPage() {
  const { user, cart, setCart } = useShop()
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const isAdmin = user.role === 'ADMIN'

  // read the cart again: a seller could have changed a price since we opened the site
  useEffect(() => {
    if (isAdmin) return
    api('/cart').then(setCart).catch((e) => setError(e.message))
  }, [isAdmin, setCart])

  // every change: ask the backend, then show the cart it sends back
  async function change(item, options) {
    setError('')
    setSaving(true)
    try {
      setCart(await api(`/cart/items/${item.id}`, options))
    } catch (e) {
      setError(e.message)
    } finally {
      setSaving(false)
    }
  }

  if (isAdmin) {
    return <main className="wrap page"><div className="panel empty"><p>The admin account can't buy products.</p></div></main>
  }
  if (!cart) {
    return <main className="wrap page">{error && <p className="error" role="alert">{error}</p>}</main>
  }
  if (cart.items.length === 0) return <EmptyCart />

  return (
    <main className="wrap page">
      <title>Cart | Marketplace</title>
      <h1 className="page-title">Your cart</h1>
      <div className="cart">
        <ul className="cart-items">
          {cart.items.map((item) => (
            <li key={item.id} className="panel">
              <Link to={`/products/${item.productId}`} className="cart-photo" tabIndex={-1} aria-hidden="true">
                <ProductImage src={item.imageUrl} />
              </Link>
              <div className="cart-name">
                <Link to={`/products/${item.productId}`}>{item.productName}</Link>
                <span>{formatLei(item.unitPrice)} each</span>
              </div>
              <div className="cart-side">
                <Price amount={item.lineTotal} />
                <QuantityPicker
                  value={item.quantity}
                  disabled={saving}
                  onChange={(quantity) => change(item, { method: 'PUT', body: { quantity } })}
                />
                <button type="button" className="link-button" disabled={saving} onClick={() => change(item, { method: 'DELETE' })}>
                  Remove<span className="visually-hidden"> {item.productName}</span>
                </button>
              </div>
            </li>
          ))}
        </ul>
        <aside className="panel cart-summary">
          <OrderSummary cart={cart} />
          {error && <p className="error" role="alert">{error}</p>}
          <Link to="/checkout" className="button">Continue</Link>
        </aside>
      </div>
    </main>
  )
}

export function EmptyCart() {
  return (
    <main className="wrap page">
      <title>Cart | Marketplace</title>
      <div className="panel empty">
        <p>Your cart is empty.</p>
        <Link to="/" className="button">Show all products</Link>
      </div>
    </main>
  )
}
