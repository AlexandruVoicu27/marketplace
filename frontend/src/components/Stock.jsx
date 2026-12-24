export default function Stock({ count }) {
  if (count === 0) return <span className="stock stock-none">Sold out</span>
  if (count <= 5) return <span className="stock stock-low">Only {count} left</span>
  return <span className="stock">In stock</span>
}
