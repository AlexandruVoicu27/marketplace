import { useState } from 'react'
import { Link } from 'react-router-dom'
import AddToCartButton from './AddToCartButton.jsx'
import Price from './Price.jsx'
import ProductImage from './ProductImage.jsx'
import Stock from './Stock.jsx'

export default function ProductCard({ product }) {
  const [error, setError] = useState('')

  return (
    <article className="card">
      <div className="card-photo"><ProductImage src={product.imageUrl} /></div>
      {/* the link covers the whole card, see .card-link::after */}
      <h2><Link to={`/products/${product.id}`} className="card-link">{product.name}</Link></h2>
      <span className="muted">Sold by {product.sellerName}</span>
      <Stock count={product.stock} />
      <Price amount={product.price} />
      {error && <p className="error" role="alert">{error}</p>}
      <AddToCartButton product={product} onError={setError} />
    </article>
  )
}
