import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useShop } from '../ShopContext.jsx'
import Icon from './Icon.jsx'

export default function AddToCartButton({ product, quantity = 1, onError }) {
  const { user, addToCart } = useShop()
  const navigate = useNavigate()
  const location = useLocation()
  const [status, setStatus] = useState('ready')   // ready, saving, added

  // show "Added" for a moment, then the normal text again
  useEffect(() => {
    if (status !== 'added') return
    const timer = setTimeout(() => setStatus('ready'), 1500)
    return () => clearTimeout(timer)
  }, [status])

  async function handleClick() {
    if (!user) {
      navigate('/login', { state: { from: location.pathname + location.search } })
      return
    }
    onError('')
    setStatus('saving')
    try {
      await addToCart(product.id, quantity)
      setStatus('added')
    } catch (error) {
      setStatus('ready')
      onError(error.message)
    }
  }

  if (user?.role === 'ADMIN') return null
  if (product.stock === 0) return <button type="button" className="button" disabled>Sold out</button>
  return (
    <button type="button" className="button" onClick={handleClick} disabled={status === 'saving'}>
      <Icon name={status === 'added' ? 'check' : 'cart'} />
      <span aria-live="polite">{status === 'added' ? 'Added' : 'Add to cart'}</span>
      <span className="visually-hidden">: {product.name}</span>
    </button>
  )
}
