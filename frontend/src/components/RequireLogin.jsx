import { Navigate, useLocation } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'

// Pages for logged-in users. Guests go to the login page and come back here afterwards.
// This only makes the site nicer to use; the real protection is SecurityConfig in the backend.
export default function RequireLogin({ children }) {
  const { user, loading } = useShop()
  const location = useLocation()

  if (loading) return null
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  return children
}
