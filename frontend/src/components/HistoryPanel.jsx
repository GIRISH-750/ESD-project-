import { useEffect, useState } from 'react'
import { api } from '../api'
import Alert from './Alert'
import HistoryTable from './HistoryTable'

// Accounts view of all past faculty salary payments, filterable by faculty member.
export default function HistoryPanel() {
  const [faculty, setFaculty] = useState([])
  const [employeeId, setEmployeeId] = useState('')
  const [rows, setRows] = useState([])
  const [error, setError] = useState(null)

  useEffect(() => {
    api.faculty().then(setFaculty).catch(setError)
  }, [])

  useEffect(() => {
    api.history(employeeId).then((r) => { setRows(r); setError(null) }).catch(setError)
  }, [employeeId])

  return (
    <section>
      <div className="toolbar">
        <label>
          Faculty{' '}
          <select value={employeeId} onChange={(e) => setEmployeeId(e.target.value)}>
            <option value="">All faculty</option>
            {faculty.map((f) => (
              <option key={f.employeeId} value={f.employeeId}>{f.name} ({f.department})</option>
            ))}
          </select>
        </label>
      </div>
      <Alert message={error?.message} details={error?.details} />
      <HistoryTable rows={rows} />
    </section>
  )
}
