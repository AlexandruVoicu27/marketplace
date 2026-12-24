import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../../api.js'
import ConfirmButton from '../../components/ConfirmButton.jsx'
import LoadError from '../../components/LoadError.jsx'
import OrderCard from '../../components/OrderCard.jsx'
import { useApi } from '../../useApi.js'

const TABS = [
  { label: 'All', status: '' },
  { label: 'To ship', status: 'PLACED' },
  { label: 'Shipped', status: 'SHIPPED' },
  { label: 'Delivered', status: 'DELIVERED' },
  { label: 'Canceled', status: 'CANCELED' },
]

export default function AdminOrdersPage() {
  const [params, setParams] = useSearchParams()
  const status = params.get('status') ?? ''
  const { data, error, loading, setData } = useApi('/admin/orders?' + params)

  // the changed order stays on the page with its new status, so you see that it worked
  function replaceOrder(changed) {
    setData((old) => ({ ...old, content: old.content.map((order) => (order.id === changed.id ? changed : order)) }))
  }

  function goToPage(page) {
    setParams(status ? { status, page } : { page })
    window.scrollTo(0, 0)
  }

  return (
    <>
      <title>Orders | Marketplace</title>
      <div className="area-head"><h1>Orders</h1></div>
      <div className="tabs" role="group" aria-label="Which orders">
        {TABS.map((tab) => (
          <button key={tab.label} type="button" aria-pressed={tab.status === status} onClick={() => setParams(tab.status ? { status: tab.status } : {})}>{tab.label}</button>
        ))}
      </div>

      {error && <LoadError error={error} />}
      {data?.content.length === 0 && <div className="panel empty"><p>{status ? 'No orders here.' : 'Nobody has ordered anything yet.'}</p></div>}
      {data && (
        <div className={loading ? 'orders loading' : 'orders'}>
          {data.content.map((order) => <AdminOrder key={order.id} order={order} onChange={replaceOrder} />)}
        </div>
      )}
      {data?.totalPages > 1 && (
        <nav className="pages" aria-label="Pages">
          <button type="button" className="button button-light" disabled={data.first} onClick={() => goToPage(data.page - 1)}>Previous</button>
          <span>Page {data.page + 1} of {data.totalPages}</span>
          <button type="button" className="button button-light" disabled={data.last} onClick={() => goToPage(data.page + 1)}>Next</button>
        </nav>
      )}
    </>
  )
}

function AdminOrder({ order, onChange }) {
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  async function changeStatus(status) {
    setSaving(true)
    setError('')
    try {
      onChange(await api(`/admin/orders/${order.id}/status`, { method: 'PUT', body: { status } }))
    } catch (e) {
      setError(e.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <OrderCard order={order} buyer={order.buyerName} error={error}>
      {order.status === 'PLACED' && (
        <>
          <ConfirmButton label="Cancel order" confirmLabel="Yes, cancel it" cancelLabel="Keep it" disabled={saving} onConfirm={() => changeStatus('CANCELED')} />
          <button type="button" className="button" disabled={saving} onClick={() => changeStatus('SHIPPED')}>Mark as shipped</button>
        </>
      )}
      {order.status === 'SHIPPED' && (
        <button type="button" className="button" disabled={saving} onClick={() => changeStatus('DELIVERED')}>Mark as delivered</button>
      )}
    </OrderCard>
  )
}
