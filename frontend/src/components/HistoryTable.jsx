import { formatMoney } from '../api'

export default function HistoryTable({ rows, showName = true }) {
  if (rows.length === 0) return <p className="muted">No salary payments yet.</p>
  const total = rows.reduce((sum, r) => sum + Number(r.amount), 0)
  return (
    <table>
      <thead>
        <tr>
          <th>Date</th>
          {showName && <th>Faculty</th>}
          {showName && <th>Department</th>}
          <th>Description</th>
          <th className="num">Amount</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((r) => (
          <tr key={r.id}>
            <td>{r.paymentDate}</td>
            {showName && <td>{r.name}</td>}
            {showName && <td>{r.department}</td>}
            <td>{r.description}</td>
            <td className="num">{formatMoney(r.amount)}</td>
          </tr>
        ))}
      </tbody>
      <tfoot>
        <tr>
          <td colSpan={showName ? 4 : 2}>Total ({rows.length} payments)</td>
          <td className="num">{formatMoney(total)}</td>
        </tr>
      </tfoot>
    </table>
  )
}
