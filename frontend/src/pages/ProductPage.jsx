import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api.js'
import AddToCartButton from '../components/AddToCartButton.jsx'
import Price from '../components/Price.jsx'
import ProductImage from '../components/ProductImage.jsx'
import QuantityPicker from '../components/QuantityPicker.jsx'
import Stock from '../components/Stock.jsx'
import { useShop } from '../ShopContext.jsx'

export default function ProductPage() {
  const { id } = useParams()   // the 5 in /products/5
  const { user } = useShop()
  const [product, setProduct] = useState(null)
  const [quantity, setQuantity] = useState(1)
  const [error, setError] = useState('')        // the product didn't load
  const [cartError, setCartError] = useState('')

  useEffect(() => {
    let ignore = false
    setProduct(null)
    setQuantity(1)
    setError('')
    setCartError('')
    api(`/products/${id}`)
      .then((data) => !ignore && setProduct(data))
      .catch((e) => !ignore && setError(e.status === 404 ? 'This product is no longer in the shop.' : e.message))
    return () => { ignore = true }
  }, [id])

  if (error) {
    return (
      <main className="wrap page">
        <div className="panel empty">
          <p role="alert">{error}</p>
          <Link to="/" className="button">Show all products</Link>
        </div>
      </main>
    )
  }
  if (!product) return <main className="wrap page" />

  const canBuy = product.stock > 0 && user?.role !== 'ADMIN'
  return (
    <main className="wrap page">
      <title>{`${product.name} | Marketplace`}</title>
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <Link to="/">All products</Link>
        <span aria-hidden="true">/</span>
        <Link to={`/?categoryId=${product.categoryId}`}>{product.categoryName}</Link>
      </nav>

      <div className="panel product">
        <div className="product-photo"><ProductImage src={product.imageUrl} alt={product.name} /></div>
        <div className="product-info">
          <h1>{product.name}</h1>
          <span className="muted">Sold by <b>{product.sellerName}</b></span>
          {product.description && (
            <>
              <h2>Description</h2>
              <p className="product-description">{product.description}</p>
            </>
          )}
        </div>
        <div className="buy-box">
          <Price amount={product.price} />
          <Stock count={product.stock} />
          {canBuy && <QuantityPicker value={quantity} max={product.stock} onChange={setQuantity} />}
          {cartError && <p className="error" role="alert">{cartError}</p>}
          <AddToCartButton product={product} quantity={quantity} onError={setCartError} />
        </div>
      </div>
    </main>
  )
}
