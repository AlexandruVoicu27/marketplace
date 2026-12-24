import { Link } from 'react-router-dom'
import LoadError from '../../components/LoadError.jsx'
import MonthPicker, { useMonth } from '../../components/MonthPicker.jsx'
import MonthTiles from '../../components/MonthTiles.jsx'
import ProductImage from '../../components/ProductImage.jsx'
import SalesChart from '../../components/SalesChart.jsx'
import { count, formatLei, formatMonth } from '../../format.js'
import { useApi } from '../../useApi.js'

export default function SellerDashboardPage() {
  const month = useMonth()
  const { data, error, loading } = useApi('/seller/dashboard?month=' + month)

  if (error) return <LoadError error={error} />
  if (!data) return null

  if (data.products.length === 0) {
    return (
      <div className="panel empty">
        <title>My shop | Marketplace</title>
        <p>Welcome! Add your first product, and your sales will show up here.</p>
        <Link to="/seller/products/new" className="button">Add a product</Link>
      </div>
    )
  }

  const onSale = data.products.filter((product) => product.active)
  const soldOut = onSale.filter((product) => product.stock === 0)
  const almostOut = onSale.filter((product) => product.stock > 0 && product.stock <= 5)

  return (
    <div className={loading ? 'dashboard loading' : 'dashboard'}>
      <title>My shop | Marketplace</title>
      <div className="area-head">
        <h1>My shop</h1>
        <MonthPicker />
      </div>

      {soldOut.length + almostOut.length > 0 && (
        <section className="todo">
          <h2>Needs your attention</h2>
          <ul>
            {[...soldOut, ...almostOut].map((product) => (
              <li key={product.productId}>
                <span><b>{product.productName}</b> {product.stock === 0 ? 'is sold out' : `has only ${product.stock} left`}</span>
                <Link to={`/seller/products/${product.productId}/edit`} className="text-link">Add stock<span className="visually-hidden"> for {product.productName}</span></Link>
              </li>
            ))}
          </ul>
        </section>
      )}

      <MonthTiles data={data} />
      <SalesChart month={data.month} days={data.days} />

      <div className="two-columns">
        <Highlight title="Sells best" product={data.bestProduct} empty={`Nothing was sold in ${formatMonth(data.month)}.`} />
        <Highlight title="Sells least" product={data.worstProduct} empty="You need at least 2 products on sale." />
      </div>

      <section className="panel table-panel">
        <h2>All products in {formatMonth(data.month)}</h2>
        <table className="table">
          <thead><tr><th>Product</th><th className="number">Sold</th><th className="number">Sales</th><th className="number">In stock</th></tr></thead>
          <tbody>
            {data.products.map((product) => (
              <tr key={product.productId}>
                <td>
                  <Link to={`/seller/products/${product.productId}?month=${data.month}`} className="text-link">{product.productName}</Link>
                  {!product.active && <span className="muted"> (hidden)</span>}
                </td>
                <td className="number">{product.unitsSold}</td>
                <td className="number">{formatLei(product.revenue)}</td>
                <td className="number">{product.stock}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  )
}

function Highlight({ title, product, empty }) {
  return (
    <section className="panel highlight">
      <h2>{title}</h2>
      {product ? (
        <div className="highlight-row">
          <div className="small-photo"><ProductImage key={product.imageUrl} src={product.imageUrl} /></div>
          <div>
            <Link to={`/seller/products/${product.productId}`} className="text-link">{product.productName}</Link>
            <p>{count(product.unitsSold, 'item')} sold, {formatLei(product.revenue)}</p>
          </div>
        </div>
      ) : <p className="muted">{empty}</p>}
    </section>
  )
}
