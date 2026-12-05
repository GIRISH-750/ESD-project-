// Shows a success or error message; for errors, also lists per-field / per-faculty reasons.
export default function Alert({ kind = 'error', message, details, onClose }) {
  if (!message) return null
  const entries = Object.entries(details ?? {})
  return (
    <div className={`alert alert-${kind}`} role={kind === 'error' ? 'alert' : 'status'}>
      <div className="alert-head">
        <strong>{message}</strong>
        {onClose && (
          <button className="link" onClick={onClose} aria-label="Dismiss">
            ✕
          </button>
        )}
      </div>
      {entries.length > 0 && (
        <ul>
          {entries.map(([key, reason]) => (
            <li key={key}>
              {key}: {reason}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
