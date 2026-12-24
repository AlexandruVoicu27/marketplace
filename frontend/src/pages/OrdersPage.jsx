import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { api } from '../api.js'
import ConfirmButton from '../components/ConfirmButton.jsx'
import OrderCard from '../components/OrderCard.jsx'
import { useShop } from '../ShopContext.jsx'
import { useApi } from '../useApi.js'

export default function OrdersPage() {
  const { user } = useShop()
  if (user.role === 'ADMIN') {
    return (
      <main className="wrap page">
        <div className="panel empty">
          <p>The admin account has no orders of its own.</p>
          <Link to="/admin/orders" className="button">See everyone's orders</Link>
        </div>
      </main>
    )
  }
  return <MyOrders />
}

function MyOrders() {
  const location = useLocation()
  const { data: orders, error, setData } = useApi('/orders/my')

  // put the changed order in the list, in the place of the old one
  function replaceOrder(changed) {
    setData((old) => old.map((order) => (order.id === changed.id ? changed : order)))
  }

  return (
    <main className="wrap page">
      <title>My orders | Marketplace</title>
      <h1 className="page-title">My orders</h1>
      {location.state?.placedId && <p className="notice" role="status">Order {location.state.placedId} is placed. Thank you!</p>}
      {error && <p className="error" role="alert">{error.message}</p>}
      {orders?.length === 0 && (
        <div className="panel empty">
          <p>You haven't ordered anything yet.</p>
          <Link to="/" className="button">Show all products</Link>
        </div>
      )}
      <div className="orders">
        {orders?.map((order) => <MyOrder key={order.id} order={order} onChange={replaceOrder} />)}
      </div>
    </main>
  )
}

function MyOrder({ order, onChange }) {
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  async function cancel() {
    setSaving(true)
    setError('')
    try {
      onChange(await api(`/orders/my/${order.id}/cancel`, { method: 'PUT' }))
    } catch (e) {
      setError(e.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <OrderCard order={order} error={error}>
      {order.status === 'PLACED' && <ConfirmButton label="Cancel order" confirmLabel="Yes, cancel it" cancelLabel="Keep it" disabled={saving} onConfirm={cancel} />}
    </OrderCard>
  )
}
