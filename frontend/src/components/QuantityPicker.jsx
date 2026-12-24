import Icon from './Icon.jsx'

export default function QuantityPicker({ value, max = Infinity, onChange, disabled = false }) {
  return (
    <div className="quantity" role="group" aria-label="Quantity">
      <button type="button" aria-label="One less" disabled={disabled || value <= 1} onClick={() => onChange(value - 1)}>
        <Icon name="minus" size={18} />
      </button>
      <span aria-live="polite">{value}</span>
      <button type="button" aria-label="One more" disabled={disabled || value >= max} onClick={() => onChange(value + 1)}>
        <Icon name="plus" size={18} />
      </button>
    </div>
  )
}
