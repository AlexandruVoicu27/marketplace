// 1349 -> "1.349,00 lei"
export function formatLei(amount) {
  return amount.toLocaleString('ro-RO', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' lei'
}

// "2026-12-22T10:15:00" -> "22 December 2026"
export function formatDate(dateTime) {
  return new Date(dateTime).toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' })
}

// "2026-12-03" -> "3 December"
export function formatDay(date) {
  return new Date(date + 'T00:00').toLocaleDateString('en-GB', { day: 'numeric', month: 'long' })
}

// "2026-12" -> "December 2026"
export function formatMonth(month) {
  return new Date(month + '-01T00:00').toLocaleDateString('en-GB', { month: 'long', year: 'numeric' })
}

// the month before or after: shiftMonth('2026-12', 1) -> "2027-01"
export function shiftMonth(month, by) {
  const [year, number] = month.split('-').map(Number)
  const date = new Date(year, number - 1 + by, 1)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
}

export function currentMonth() {
  const today = new Date()
  return shiftMonth(`${today.getFullYear()}-${today.getMonth() + 1}`, 0)
}

// count(1, 'order') -> "1 order", count(3, 'order') -> "3 orders"
export function count(number, word, plural = word + 's') {
  return `${number} ${number === 1 ? word : plural}`
}
