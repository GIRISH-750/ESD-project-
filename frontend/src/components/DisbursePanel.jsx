import { useCallback, useEffect, useMemo, useState } from 'react'
import { api, formatMoney, today } from '../api'
import Alert from './Alert'
import SalaryEditor from './SalaryEditor'

// Main Accounts screen: list faculty, edit salary, select and disburse.
export default function DisbursePanel() {
  const [departments, setDepartments] = useState([])
  const [departmentId, setDepartmentId] = useState('')
  const [faculty, setFaculty] = useState([])
  const [loading, setLoading] = useState(true)
  const [selected, setSelected] = useState(new Set())
  const [editingId, setEditingId] = useState(null)
  const [paymentDate, setPaymentDate] = useState(today())
  const [description, setDescription] = useState('')
  const [confirming, setConfirming] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const [success, setSuccess] = useState('')

  const load = useCallback(async () => {
    setLoading(true)
    try {
      setFaculty(await api.faculty(departmentId))
      setError(null)
    } catch (e) {
      setError(e)
    } finally {
      setLoading(false)
    }
  }, [departmentId])

  useEffect(() => {
    api.departments().then(setDepartments).catch(setError)
  }, [])

  useEffect(() => {
    setSelected(new Set())
    load()
  }, [load])

  const chosen = useMemo(() => faculty.filter((f) => selected.has(f.employeeId)), [faculty, selected])
  const total = chosen.reduce((sum, f) => sum + Number(f.salary), 0)

  function toggle(id) {
    const next = new Set(selected)
    next.has(id) ? next.delete(id) : next.add(id)
    setSelected(next)
    setConfirming(false)
  }

  function selectAllUnpaid() {
    setSelected(new Set(faculty.filter((f) => !f.paidThisMonth && f.salary > 0).map((f) => f.employeeId)))
    setConfirming(false)
  }

  async function saveSalary(id, salary) {
    setBusy(true)
    try {
      const updated = await api.updateSalary(id, salary)
      setFaculty((list) => list.map((f) => (f.employeeId === id ? updated : f)))
      setEditingId(null)
      setSuccess(`Salary of ${updated.name} updated to ${formatMoney(updated.salary)}.`)
      setError(null)
    } catch (e) {
      setError(e)
    } finally {
      setBusy(false)
    }
  }

  function askConfirm() {
    setSuccess('')
    if (chosen.length === 0) return setError({ message: 'Select at least one faculty member' })
    if (!paymentDate) return setError({ message: 'Choose a payment date' })
    if (paymentDate > today()) return setError({ message: 'Payment date cannot be in the future' })
    if (description.length > 255) return setError({ message: 'Description can be at most 255 characters' })
    setError(null)
    setConfirming(true)
  }

  async function disburse() {
    setBusy(true)
    try {
      const result = await api.disburse(chosen.map((f) => f.employeeId), paymentDate, description.trim())
      setSuccess(`Disbursed ${formatMoney(result.totalAmount)} to ${result.count} faculty on ${result.paymentDate}.`)
      setSelected(new Set())
      setDescription('')
      setError(null)
      await load()
    } catch (e) {
      setError(e)
    } finally {
      setBusy(false)
      setConfirming(false)
    }
  }

  return (
    <section>
      <div className="toolbar">
        <label>
          Department{' '}
          <select value={departmentId} onChange={(e) => setDepartmentId(e.target.value)}>
            <option value="">All departments</option>
            {departments.map((d) => (
              <option key={d.departmentId} value={d.departmentId}>{d.name}</option>
            ))}
          </select>
        </label>
        <button className="button" onClick={selectAllUnpaid} disabled={loading}>Select all unpaid this month</button>
        <button className="button" onClick={() => setSelected(new Set())} disabled={selected.size === 0}>Clear</button>
      </div>

      <Alert message={error?.message} details={error?.details} onClose={() => setError(null)} />
      <Alert kind="success" message={success} onClose={() => setSuccess('')} />

      {loading ? (
        <p className="muted">Loading faculty…</p>
      ) : faculty.length === 0 ? (
        <p className="muted">No faculty in this department.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th></th>
              <th>ID</th>
              <th>Name</th>
              <th>Title</th>
              <th>Department</th>
              <th className="num">Monthly salary</th>
              <th>Last paid</th>
            </tr>
          </thead>
          <tbody>
            {faculty.map((f) => (
              <tr key={f.employeeId} className={selected.has(f.employeeId) ? 'selected' : ''}>
                <td>
                  <input
                    type="checkbox"
                    checked={selected.has(f.employeeId)}
                    onChange={() => toggle(f.employeeId)}
                    aria-label={`Select ${f.name}`}
                  />
                </td>
                <td>{f.employeeId}</td>
                <td>
                  {f.name}
                  <div className="muted small">{f.email}</div>
                </td>
                <td>{f.title}</td>
                <td>{f.department}</td>
                <td className="num">
                  {editingId === f.employeeId ? (
                    <SalaryEditor
                      initial={f.salary}
                      busy={busy}
                      onSave={(n) => saveSalary(f.employeeId, n)}
                      onCancel={() => setEditingId(null)}
                    />
                  ) : (
                    <>
                      {f.salary > 0 ? formatMoney(f.salary) : <span className="warn">Not set</span>}{' '}
                      <button className="link" onClick={() => setEditingId(f.employeeId)}>Edit</button>
                    </>
                  )}
                </td>
                <td>
                  {f.lastPaidOn ?? '—'}
                  {f.paidThisMonth && <span className="badge">paid this month</span>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <div className="card disburse">
        <h3>Disburse salary</h3>
        <div className="form-row">
          <label>
            Payment date
            <input type="date" value={paymentDate} max={today()} onChange={(e) => setPaymentDate(e.target.value)} />
          </label>
          <label className="grow">
            Description (optional)
            <input
              value={description}
              maxLength={255}
              placeholder="Defaults to “Salary for <Month Year>”"
              onChange={(e) => setDescription(e.target.value)}
            />
          </label>
        </div>
        <p>
          <strong>{chosen.length}</strong> selected · total <strong>{formatMoney(total)}</strong>
        </p>
        {confirming ? (
          <div className="confirm">
            Pay {formatMoney(total)} to {chosen.length} faculty dated {paymentDate}?{' '}
            <button className="button primary" onClick={disburse} disabled={busy}>
              {busy ? 'Disbursing…' : 'Yes, disburse'}
            </button>{' '}
            <button className="button" onClick={() => setConfirming(false)} disabled={busy}>Cancel</button>
          </div>
        ) : (
          <button className="button primary" onClick={askConfirm} disabled={busy}>Disburse selected</button>
        )}
      </div>
    </section>
  )
}
