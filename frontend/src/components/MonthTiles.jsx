import { formatDay, formatLei } from '../format.js'
import StatTile from './StatTile.jsx'

// The numbers of one month; the seller and the admin dashboards have the same ones
export default function MonthTiles({ data }) {
  return (
    <div className="panel stats">
      <StatTile big label="Sales" value={formatLei(data.revenue)} note="Without canceled orders" />
      <StatTile label="Orders" value={data.orderCount} />
      <StatTile label="Items sold" value={data.unitsSold} />
      <StatTile
        label="Best day"
        value={data.bestDay ? formatDay(data.bestDay.date) : 'None yet'}
        note={data.bestDay && formatLei(data.bestDay.revenue)}
      />
    </div>
  )
}
