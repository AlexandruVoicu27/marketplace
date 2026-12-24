import { Link, useParams } from 'react-router-dom'
import LoadError from '../../components/LoadError.jsx'
import MonthPicker, { useMonth } from '../../components/MonthPicker.jsx'
import ProductImage from '../../components/ProductImage.jsx'
import SalesChart from '../../components/SalesChart.jsx'
import StatTile from '../../components/StatTile.jsx'
import Stock from '../../components/Stock.jsx'
import { formatLei, formatMonth } from '../../format.js'
import { useApi } from '../../useApi.js'

export default function ProductStatsPage() {
  const { id } = useParams()
  const month = useMonth()
  const { data, error, loading } = useApi(`/seller/dashboard/products/${id}?month=${month}`)

  if (error) return <LoadError error={error} />
  if (!data) return null

  const { product } = data
  return (
    <div className={loading ? 'dashboard loading' : 'dashboard'}>
      <title>{`${product.name} | Marketplace`}</title>
      <div className="area-head">
        <h1>{product.name}</h1>
        <MonthPicker />
      </div>

      <section className="panel highlight highlight-row">
        <div className="small-photo"><ProductImage key={product.imageUrl} src={product.imageUrl} /></div>
        <div>
          <b>{formatLei(product.price)}</b>
          <p>{product.active ? <Stock count={product.stock} /> : <span className="muted">Hidden from the shop</span>}</p>
        </div>
        <span className="highlight-links">
          <Link to={`/seller/products/${id}/edit`} className="text-link">Edit</Link>
          {product.active && <Link to={`/products/${id}`} className="text-link">See it in the shop</Link>}
        </span>
      </section>

      <div className="panel stats">
        <StatTile big label={`Sales in ${formatMonth(data.month)}`} value={formatLei(data.revenue)} />
        <StatTile label="Items sold" value={data.unitsSold} />
        <StatTile label="Sales of all time" value={formatLei(data.totalRevenue)} />
        <StatTile label="Items sold of all time" value={data.totalUnitsSold} />
      </div>
      <SalesChart month={data.month} days={data.days} />
    </div>
  )
}
