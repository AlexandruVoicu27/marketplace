import { count } from '../format.js'
import Price from './Price.jsx'

// What the order costs. Used in the cart and on the order details page
export default function OrderSummary({ cart }) {
  return (
    <>
      <h2>Order summary</h2>
      <dl className="summary">
        <div><dt>Products, {count(cart.totalItems, 'item')}</dt><dd><Price amount={cart.total} /></dd></div>
        <div><dt>Delivery</dt><dd className="free">Free</dd></div>
        <div className="summary-total"><dt>Total</dt><dd><Price amount={cart.total} /></dd></div>
      </dl>
    </>
  )
}
