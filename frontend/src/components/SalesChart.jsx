import { useState } from 'react'
import { count, formatDay, formatLei, formatMonth } from '../format.js'

// Sales per day, one bar for every day of the month
export default function SalesChart({ month, days }) {
  const [active, setActive] = useState(null)   // the day under the mouse (0 = the 1st)

  // the backend sends only the days with sales, the chart needs all of them
  const [year, number] = month.split('-').map(Number)
  const dayCount = new Date(year, number, 0).getDate()
  const bars = Array.from({ length: dayCount }, (_, i) => {
    const date = `${month}-${String(i + 1).padStart(2, '0')}`
    return days.find((day) => day.date === date) ?? { date, unitsSold: 0, revenue: 0 }
  })
  const top = niceTop(Math.max(...bars.map((bar) => bar.revenue)))
  const shown = active === null ? null : bars[Math.min(active, dayCount - 1)]

  function handleKey(event) {
    const step = { ArrowLeft: -1, ArrowRight: 1 }[event.key]
    if (!step) return
    event.preventDefault()
    setActive((old) => Math.min(dayCount - 1, Math.max(0, old === null ? 0 : old + step)))
  }

  return (
    <section className="panel chart-panel">
      <h2>Sales per day</h2>
      {days.length === 0 ? (
        <p className="muted">Nothing was sold in {formatMonth(month)}.</p>
      ) : (
        <>
          <div
            className="chart"
            role="group"
            tabIndex={0}
            aria-label={`Sales per day in ${formatMonth(month)}. Use the left and right arrows to read the days.`}
            onKeyDown={handleKey}
            onFocus={(e) => e.target.matches(':focus-visible') && setActive(0)}
            onBlur={() => setActive(null)}
            onPointerLeave={() => setActive(null)}
          >
            {[1, 0.5, 0].map((part) => (
              <div key={part} className="chart-line" style={{ bottom: `${part * 100}%` }}>
                <span>{(top * part).toLocaleString('ro-RO')}</span>
              </div>
            ))}
            <div className="chart-bars">
              {bars.map((bar, i) => (
                <div key={bar.date} className={shown === bar ? 'chart-day active' : 'chart-day'} onPointerEnter={() => setActive(i)}>
                  <div className="chart-bar" style={{ height: `${(bar.revenue / top) * 100}%` }} />
                  {(i === 0 || (i + 1) % 5 === 0) && i !== 30 && <span className="chart-label">{i + 1}</span>}
                </div>
              ))}
            </div>
            {shown && (
              <div className="chart-tip" role="status" style={tipPosition(bars.indexOf(shown), dayCount)}>
                <strong>{formatLei(shown.revenue)}</strong>
                <span>{formatDay(shown.date)}, {count(shown.unitsSold, 'item')}</span>
              </div>
            )}
          </div>
          <details className="chart-table">
            <summary>Show as a table</summary>
            <table className="table">
              <thead><tr><th>Day</th><th className="number">Items</th><th className="number">Sales</th></tr></thead>
              <tbody>
                {days.map((day) => (
                  <tr key={day.date}><td>{formatDay(day.date)}</td><td className="number">{day.unitsSold}</td><td className="number">{formatLei(day.revenue)}</td></tr>
                ))}
              </tbody>
            </table>
          </details>
        </>
      )}
    </section>
  )
}

// a round number above the highest bar: 1240 -> 2000, 5062 -> 6000
function niceTop(max) {
  if (max <= 0) return 1
  const power = 10 ** Math.floor(Math.log10(max))
  return [1, 2, 3, 4, 5, 6, 8, 10].map((n) => n * power).find((n) => n >= max)
}

// next to its bar, but never outside the chart
function tipPosition(index, dayCount) {
  const place = (index + 0.5) / dayCount
  return { left: `${place * 100}%`, transform: `translateX(${-place * 100}%)` }
}
