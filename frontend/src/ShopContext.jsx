import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api } from './api.js'

// Things many pages need: who is logged in, what is in the cart, and the categories.
// Any component can read them with: const { user, cart } = useShop()
const ShopContext = createContext(null)

export function useShop() {
  return useContext(ShopContext)
}

export function ShopProvider({ children }) {
  const [user, setUser] = useState(null)
  const [cart, setCart] = useState(null)
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)   // true until we know if somebody is logged in

  // the admin has no cart (the backend answers 403)
  const loadCart = useCallback(async (who) => {
    setCart(who.role === 'ADMIN' ? null : await api('/cart'))
  }, [])

  // the categories are shown in the header and in the filters
  const loadCategories = useCallback(async () => setCategories(await api('/categories')), [])
  useEffect(() => {
    loadCategories().catch(() => {})   // without them the products still work
  }, [loadCategories])

  // when the site opens: ask the backend who we are (the session cookie is sent automatically)
  useEffect(() => {
    api('/auth/me')
      .then((me) => {
        setUser(me)
        return loadCart(me)
      })
      .catch(() => {})   // 401 = guest, that's fine
      .finally(() => setLoading(false))
  }, [loadCart])

  // api.js sends this event when the backend answers 401
  useEffect(() => {
    const forgetUser = () => {
      setUser(null)
      setCart(null)
    }
    window.addEventListener('session-ended', forgetUser)
    return () => window.removeEventListener('session-ended', forgetUser)
  }, [])

  async function login(email, password) {
    const me = await api('/auth/login', { method: 'POST', body: { email, password } })
    // a cart that doesn't load must not look like a failed login
    await loadCart(me).catch(() => setCart(null))
    setUser(me)
  }

  async function register(form) {
    await api('/auth/register', { method: 'POST', body: form })
    await login(form.email, form.password)   // the backend doesn't log us in after register
  }

  async function logout() {
    await api('/auth/logout', { method: 'POST' })
    setUser(null)
    setCart(null)
  }

  async function addToCart(productId, quantity) {
    setCart(await api('/cart/items', { method: 'POST', body: { productId, quantity } }))
  }

  const value = { user, cart, categories, loading, setCart, loadCategories, login, register, logout, addToCart }
  return <ShopContext value={value}>{children}</ShopContext>
}
