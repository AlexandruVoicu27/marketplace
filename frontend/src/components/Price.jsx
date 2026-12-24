import { formatLei } from '../format.js'

// 199.99 -> 199 with a small 99 on top, like in the shops here
export default function Price({ amount }) {
  const text = formatLei(amount)                              // "199,99 lei"
  const [lei, bani] = text.replace(' lei', '').split(',')
  return (
    <span className="price">
      {/* screen readers get the normal price */}
      <span className="visually-hidden">{text}</span>
      <span aria-hidden="true">{lei}<sup>{bani}</sup> lei</span>
    </span>
  )
}
