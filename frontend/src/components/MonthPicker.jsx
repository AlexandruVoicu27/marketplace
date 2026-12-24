import { useSearchParams } from 'react-router-dom'
import { currentMonth, formatMonth, shiftMonth } from '../format.js'
import Icon from './Icon.jsx'

// the month lives in the address (?month=2026-11), so Back and Refresh work
export function useMonth() {
  const [params] = useSearchParams()
  const month = params.get('month')
  return /^\d{4}-(0[1-9]|1[0-2])$/.test(month) ? month : currentMonth()
}

export default function MonthPicker() {
  const month = useMonth()
  const [, setParams] = useSearchParams()

  return (
    <div className="month-picker">
      <button type="button" aria-label="Previous month" onClick={() => setParams({ month: shiftMonth(month, -1) })}><Icon name="left" /></button>
      <span aria-live="polite">{formatMonth(month)}</span>
      <button type="button" aria-label="Next month" disabled={month >= currentMonth()} onClick={() => setParams({ month: shiftMonth(month, 1) })}><Icon name="right" /></button>
    </div>
  )
}
