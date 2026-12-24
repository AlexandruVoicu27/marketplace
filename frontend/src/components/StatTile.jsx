// One number with its name, and optionally a line that explains it
export default function StatTile({ label, value, note, big }) {
  return (
    <div className={big ? 'stat stat-big' : 'stat'}>
      <span className="stat-label">{label}</span>
      <strong>{value}</strong>
      {note && <span className="muted">{note}</span>}
    </div>
  )
}
