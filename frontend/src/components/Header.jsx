import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'
import Icon from './Icon.jsx'

export default function Header() {
  const { user, cart, categories, loading, logout } = useShop()
  const navigate = useNavigate()
  const location = useLocation()
  const [params] = useSearchParams()
  const currentSearch = params.get('search') ?? ''
  const currentCategory = location.pathname === '/' ? params.get('categoryId') : null
  const isAdmin = user?.role === 'ADMIN'

  function handleSearch(event) {
    event.preventDefault()
    const text = new FormData(event.currentTarget).get('search').trim()
    navigate(text ? '/?search=' + encodeURIComponent(text) : '/')
  }

  async function handleLogout() {
    navigate('/')   // first leave pages like /orders, which would send a guest to the login page
    try {
      await logout()
    } catch (error) {
      alert(error.message)
    }
  }

  return (
    <header>
      <div className="topbar">
        <div className="wrap topbar-row">
          <Link to="/" className="logo"><img src="/favicon.svg" alt="" width="34" height="34" />Marketplace</Link>

          {/* key: when the address changes, the box is filled again with the current search */}
          <form className="search" role="search" onSubmit={handleSearch} key={currentSearch}>
            <input type="search" name="search" aria-label="Search products" placeholder="What are you looking for?" defaultValue={currentSearch} />
            <button aria-label="Search"><Icon name="search" size={22} /></button>
          </form>

          <nav className="account" aria-label="Account">
            {!loading && (user ? (
              <>
                <span className="account-item">
                  <Icon name="user" size={24} />
                  <span><b>{user.fullName}</b><button type="button" className="link-button" onClick={handleLogout}>Log out</button></span>
                </span>
                {isAdmin && <Link to="/admin" className="account-item"><Icon name="chart" size={24} /><b>Admin</b></Link>}
                {user.role === 'SELLER' && <Link to="/seller" className="account-item"><Icon name="shop" size={24} /><b>My shop</b></Link>}
                {!isAdmin && <Link to="/orders" className="account-item"><Icon name="box" size={24} /><b>My orders</b></Link>}
              </>
            ) : (
              <Link to="/login" className="account-item"><Icon name="user" size={24} /><b>Log in</b></Link>
            ))}
            {!isAdmin && (
              <Link to="/cart" className="account-item">
                <span className="cart-icon">
                  <Icon name="cart" size={26} />
                  {cart?.totalItems > 0 && <span className="badge">{cart.totalItems}</span>}
                </span>
                <b>Cart</b>
              </Link>
            )}
          </nav>
        </div>
      </div>

      <nav className="category-bar" aria-label="Categories">
        <div className="wrap category-row">
          <Link to="/" className={location.pathname === '/' && !location.search ? 'active' : ''}>All products</Link>
          {categories.map((c) => (
            <Link key={c.id} to={`/?categoryId=${c.id}`} className={currentCategory === String(c.id) ? 'active' : ''}>{c.name}</Link>
          ))}
          {!loading && !user && <Link to="/register" className="sell-link">Sell on Marketplace</Link>}
        </div>
      </nav>
    </header>
  )
}
