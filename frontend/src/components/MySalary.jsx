import { useEffect, useState } from 'react'
import { api } from '../api'
import Alert from './Alert'
import HistoryTable from './HistoryTable'

// Normal User (faculty) view: own salary history only.
export default function MySalary() {
  const [rows, setRows] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    api.mySalary().then(setRows).catch(setError)
  }, [])

  return (
    <section>
      <h2>My salary history</h2>
      <Alert message={error?.message} details={error?.details} />
      {rows === null && !error ? <p className="muted">Loading…</p> : rows && <HistoryTable rows={rows} showName={false} />}
    </section>
  )
}
