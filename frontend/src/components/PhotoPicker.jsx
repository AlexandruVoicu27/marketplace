import { useEffect, useRef, useState } from 'react'
import { PHOTO_TYPES, preparePhoto } from '../photo.js'
import ProductImage from './ProductImage.jsx'

// The photo of a product: drop a file, choose one, or paste a link.
// src = the photo shown now; link = the text of the link; onPhoto gets the prepared file
export default function PhotoPicker({ src, link, preparing, onPreparing, onPhoto, onLink, onRemove }) {
  const input = useRef(null)
  const [dragging, setDragging] = useState(false)
  const [linkOpen, setLinkOpen] = useState(false)
  const [error, setError] = useState('')

  // a photo dropped next to the area would open in the browser and the whole form would be lost
  useEffect(() => {
    const stop = (event) => event.preventDefault()
    window.addEventListener('dragover', stop)
    window.addEventListener('drop', stop)
    return () => {
      window.removeEventListener('dragover', stop)
      window.removeEventListener('drop', stop)
    }
  }, [])

  async function usePhoto(files) {
    setError('')
    if (files.length === 0) return setError('Drop a photo file from your computer.')
    if (files.length > 1) return setError('A product has one photo. Drop only one file.')
    onPreparing(true)
    try {
      onPhoto(await preparePhoto(files[0]))
      setLinkOpen(false)
    } catch (e) {
      setError(e.message)
    } finally {
      onPreparing(false)
    }
  }

  function handleDrop(event) {
    event.preventDefault()
    setDragging(false)
    if (!preparing) usePhoto([...event.dataTransfer.files])
  }

  function handleRemove() {
    setError('')
    setLinkOpen(false)
    onRemove()
  }

  return (
    <div className="photo-field" role="group" aria-labelledby="photo-title">
      <span id="photo-title" className="photo-title">Photo</span>
      <div
        className={`drop-area${dragging ? ' drop-area-over' : ''}${src ? ' drop-area-full' : ''}`}
        onDragOver={(event) => { event.preventDefault(); setDragging(true) }}
        // moving over the buttons inside also sends dragleave: only leaving the whole area counts
        onDragLeave={(event) => { if (!event.currentTarget.contains(event.relatedTarget)) setDragging(false) }}
        onDrop={handleDrop}
      >
        {/* key: try again when the address changes */}
        {src && <div className="drop-photo"><ProductImage key={src} src={src} alt="The photo of this product" /></div>}
        <div className="drop-side">
          <p className="drop-text" role="status">
            {preparing ? 'Preparing the photo…' : dragging ? 'Let go to add the photo' : src ? 'Drop another photo to replace it' : 'Drop a photo here'}
          </p>
          <div className="drop-buttons">
            <button type="button" className="button" disabled={preparing} onClick={() => input.current.click()}>{src ? 'Change photo' : 'Choose a photo'}</button>
            {src
              ? <button type="button" className="button button-light" disabled={preparing} onClick={handleRemove}>Remove</button>
              : !linkOpen && <button type="button" className="button button-light" onClick={() => setLinkOpen(true)}>Use a link</button>}
          </div>
          <p className="help">JPG, PNG or WebP. A white background looks best.</p>
        </div>
        <input
          ref={input}
          type="file"
          accept={PHOTO_TYPES.join(',')}
          hidden
          onChange={(event) => {
            const files = [...event.target.files]
            event.target.value = ''   // so that choosing the same file again also counts
            if (files.length > 0) usePhoto(files)
          }}
        />
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      {linkOpen && (
        <label>
          Photo link
          <input type="text" inputMode="url" value={link} onChange={(event) => onLink(event.target.value)} maxLength={255} autoFocus placeholder="https://" />
        </label>
      )}
    </div>
  )
}
