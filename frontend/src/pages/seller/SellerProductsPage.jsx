import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { api } from '../../api.js'
import LoadError from '../../components/LoadError.jsx'
import ProductImage from '../../components/ProductImage.jsx'
import Stock from '../../components/Stock.jsx'
import { formatLei } from '../../format.js'
import { useApi } from '../../useApi.js'

export default function SellerProductsPage() {
  const location = useLocation()
  const { data: products, error, setData } = useApi('/seller/products')
  const [saving, setSaving] = useState(false)
  const [actionError, setActionError] = useState('')

  // hide = DELETE (the backend only sets active = false), show again = restore
  async function toggle(product) {
    setSaving(true)
    setActionError('')
    try {
      if (product.active) await api(`/seller/products/${product.id}`, { method: 'DELETE' })
      else await api(`/seller/products/${product.id}/restore`, { method: 'PUT' })
      setData((old) => old.map((p) => (p.id === product.id ? { ...p, active: !p.active } : p)))
    } catch (e) {
      setActionError(e.message)
    } finally {
      setSaving(false)
    }
  }

  if (error) return <LoadError error={error} />
  if (!products) return null

  return (
    <>
      <title>My products | Marketplace</title>
      {location.state?.notice && <p className="notice" role="status">{location.state.notice}</p>}
      <div className="area-head">
        <h1>My products</h1>
        <Link to="/seller/products/new" className="button">Add a product</Link>
      </div>
      {actionError && <p className="error" role="alert">{actionError}</p>}

      {products.length === 0 ? (
        <div className="panel empty"><p>You have no products yet.</p></div>
      ) : (
        <ul className="panel rows">
          {products.map((product) => (
            <li key={product.id} className={product.active ? '' : 'row-hidden'}>
              <div className="small-photo"><ProductImage key={product.imageUrl} src={product.imageUrl} /></div>
              <div className="row-main">
                <Link to={`/seller/products/${product.id}`}>{product.name}</Link>
                <span className="muted">{product.categoryName}</span>
              </div>
              <div className="row-side">
                <b className="nowrap">{formatLei(product.price)}</b>
                {product.active ? <Stock count={product.stock} /> : <span className="muted">Hidden from the shop</span>}
              </div>
              <div className="row-actions">
                <Link to={`/seller/products/${product.id}/edit`} className="text-link">Edit<span className="visually-hidden"> {product.name}</span></Link>
                <Link to={`/seller/products/${product.id}`} className="text-link">Statistics<span className="visually-hidden"> for {product.name}</span></Link>
                <button type="button" className="link-button" disabled={saving} onClick={() => toggle(product)}>
                  {product.active ? 'Hide' : 'Show again'}<span className="visually-hidden"> {product.name}</span>
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
