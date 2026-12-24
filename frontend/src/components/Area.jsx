import { Link, NavLink, Outlet } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'
import RequireLogin from './RequireLogin.jsx'

// The frame of the seller and admin pages: menu on the left, the page (Outlet) on the right.
// role only decides what we show; the real protection is SecurityConfig in the backend.
export default function Area({ role, title, links }) {
  const { user } = useShop()

  return (
    <RequireLogin>
      {user?.role === role ? (
        <main className="wrap page area">
          <nav className="panel area-menu" aria-label={title}>
            <strong>{title}</strong>
            {links.map((link) => <NavLink key={link.to} to={link.to} end={link.end}>{link.label}</NavLink>)}
          </nav>
          <div className="area-page"><Outlet /></div>
        </main>
      ) : (
        <main className="wrap page">
          <div className="panel empty">
            <p>This page is only for the {role === 'ADMIN' ? 'admin' : 'sellers'}.</p>
            <Link to="/" className="button">Show all products</Link>
          </div>
        </main>
      )}
    </RequireLogin>
  )
}
