import { useState } from 'react'

// Inline editor for one faculty member's monthly salary, with client-side checks.
export default function SalaryEditor({ initial, onSave, onCancel, busy }) {
  const [value, setValue] = useState(initial > 0 ? String(initial) : '')
  const [error, setError] = useState('')

  function submit(e) {
    e.preventDefault()
    const trimmed = value.trim()
    if (trimmed === '') return setError('Enter a salary')
    if (!/^\d+(\.\d{1,2})?$/.test(trimmed)) return setError('Use a number with at most 2 decimals')
    const n = Number(trimmed)
    if (n <= 0) return setError('Salary must be greater than 0')
    if (n > 10000000) return setError('Salary cannot exceed 1,00,00,000')
    setError('')
    onSave(n)
  }

  return (
    <form className="inline-edit" onSubmit={submit}>
      <input
        autoFocus
        inputMode="decimal"
        value={value}
        onChange={(e) => setValue(e.target.value)}
        aria-label="New salary"
        disabled={busy}
      />
      <button className="button small primary" disabled={busy}>Save</button>
      <button type="button" className="button small" onClick={onCancel} disabled={busy}>Cancel</button>
      {error && <div className="field-error">{error}</div>}
    </form>
  )
}
