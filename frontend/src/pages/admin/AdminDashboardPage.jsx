import { Link } from 'react-router-dom'
import LoadError from '../../components/LoadError.jsx'
import MonthPicker, { useMonth } from '../../components/MonthPicker.jsx'
import MonthTiles from '../../components/MonthTiles.jsx'
import RankList from '../../components/RankList.jsx'
import SalesChart from '../../components/SalesChart.jsx'
import StatTile from '../../components/StatTile.jsx'
import { count, formatLei } from '../../format.js'
import { useShop } from '../../ShopContext.jsx'
import { useApi } from '../../useApi.js'

export default function AdminDashboardPage() {
  const month = useMonth()
  const { categories } = useShop()
  const { data, error, loading } = useApi('/admin/dashboard?month=' + month)

  if (error) return <LoadError error={error} />
  if (!data) return null

  // what waits for the admin, each with a link to the page where it's solved
  const todo = [
    data.ordersToShip > 0 && { text: `${count(data.ordersToShip, 'order')} to ship`, to: '/admin/orders?status=PLACED', link: 'See orders' },
    data.sellerRequests > 0 && { text: `${count(data.sellerRequests, 'person wants', 'people want')} to sell`, to: '/admin/users', link: 'See requests' },
    categories.length === 0 && { text: 'No categories yet, so sellers can’t add products', to: '/admin/categories', link: 'Add a category' },
  ].filter(Boolean)

  return (
    <div className={loading ? 'dashboard loading' : 'dashboard'}>
      <title>Admin | Marketplace</title>
      <div className="area-head">
        <h1>The whole shop</h1>
        <MonthPicker />
      </div>

      {todo.length > 0 && (
        <section className="todo">
          <h2>Needs your attention</h2>
          <ul>
            {todo.map((item) => <li key={item.to}><b>{item.text}</b><Link to={item.to} className="text-link">{item.link}</Link></li>)}
          </ul>
        </section>
      )}

      <MonthTiles data={data} />
      <SalesChart month={data.month} days={data.days} />

      <div className="two-columns">
        <RankList
          title="Products that sell best"
          rows={data.topProducts.map((p) => ({ id: p.productId, name: p.productName, value: p.unitsSold, text: `${p.unitsSold} sold`, note: formatLei(p.revenue) }))}
        />
        <RankList
          title="Sellers with the most sales"
          rows={data.topSellers.map((s) => ({ id: s.sellerId, name: s.sellerName, value: s.revenue, text: formatLei(s.revenue), note: `${count(s.unitsSold, 'item')} sold` }))}
        />
      </div>

      <section>
        <h2 className="area-subtitle">Right now</h2>
        <div className="panel stats">
          <StatTile label="All users" value={data.userCount} note="Including the admin" />
          <StatTile label="Buyers" value={data.buyerCount} />
          <StatTile label="Sellers" value={data.sellerCount} />
          <StatTile label="Products on sale" value={data.productCount} />
        </div>
      </section>
    </div>
  )
}
