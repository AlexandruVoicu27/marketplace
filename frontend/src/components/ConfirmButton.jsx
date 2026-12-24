import { useState } from 'react'

// A button that asks once more before it does something you can't easily take back
export default function ConfirmButton({ label, confirmLabel, cancelLabel = 'No', onConfirm, disabled }) {
  const [asking, setAsking] = useState(false)

  if (!asking) {
    return <button type="button" className="link-button" disabled={disabled} onClick={() => setAsking(true)}>{label}</button>
  }
  return (
    <span className="confirm">
      <button type="button" className="button" autoFocus disabled={disabled} onClick={async () => { await onConfirm(); setAsking(false) }}>{confirmLabel}</button>
      <button type="button" className="button button-light" disabled={disabled} onClick={() => setAsking(false)}>{cancelLabel}</button>
    </span>
  )
}
