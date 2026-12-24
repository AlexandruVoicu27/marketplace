import { useState } from 'react'

// Sellers paste any image address, so it can be missing or broken
export default function ProductImage({ src, alt = '' }) {
  const [broken, setBroken] = useState(false)
  if (!src || broken) return <span className="no-image">No photo</span>
  return <img src={src} alt={alt} loading="lazy" onError={() => setBroken(true)} />
}
