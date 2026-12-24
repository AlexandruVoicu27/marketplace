// Best sold first, with a bar that shows how much it sold compared to the first one.
// rows: [{ id, name, value (the length of the bar), text (the same value, written), note }]
export default function RankList({ title, rows }) {
  const max = Math.max(...rows.map((row) => row.value), 1)
  return (
    <section className="panel rank">
      <h2>{title}</h2>
      {rows.length === 0 && <p className="muted">Nothing was sold this month.</p>}
      <ol>
        {rows.map((row) => (
          <li key={row.id}>
            <div className="rank-text"><span>{row.name}</span><b className="nowrap">{row.text}</b></div>
            <div className="rank-track"><div style={{ width: `${(row.value / max) * 100}%` }} /></div>
            <span className="muted">{row.note}</span>
          </li>
        ))}
      </ol>
    </section>
  )
}
