import { count, formatDate, formatLei } from '../format.js'

export const STATUS = { PLACED: 'Placed', SHIPPED: 'Shipped', DELIVERED: 'Delivered', CANCELED: 'Canceled' }

const PAYMENT = { CASH_ON_DELIVERY: 'Cash on delivery' }

// One order. Used in "My orders" and by the admin; children = the buttons
export default function OrderCard({ order, buyer, error, children }) {
  const pieces = order.items.reduce((sum, item) => sum + item.quantity, 0)
  return (
    <article className="panel order">
      <div className="order-head">
        <h2>Order {order.id}</h2>
        <span className={`status status-${order.status.toLowerCase()}`}>{STATUS[order.status]}</span>
        <span className="muted">{formatDate(order.createdAt)}{buyer && `, ${buyer}`}</span>
      </div>
      <ul className="order-items">
        {order.items.map((item) => (
          <li key={item.id}>
            <span>{item.quantity} × {item.productName}</span>
            <span className="nowrap">{formatLei(item.lineTotal)}</span>
          </li>
        ))}
        <li className="order-total"><span>Total, {count(pieces, 'item')}</span><span className="nowrap">{formatLei(order.totalPrice)}</span></li>
      </ul>
      <div className="order-foot">
        <span>
          Ships to {order.shippingAddress}
          {order.paymentMethod && <><br />Payment: {PAYMENT[order.paymentMethod]}</>}
        </span>
        <span className="order-actions">{children}</span>
      </div>
      {error && <p className="error" role="alert">{error}</p>}
    </article>
  )
}
