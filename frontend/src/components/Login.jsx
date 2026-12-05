import { LOGIN_URL } from '../api'

export default function Login({ error }) {
  return (
    <div className="login card">
      <h1>Academic ERP</h1>
      <p className="muted">Faculty salary disbursement</p>
      {error && <div className="alert alert-error">Login failed: {error}</div>}
      <a className="button primary" href={LOGIN_URL}>
        Sign in with Google
      </a>
      <p className="muted small">
        Accounts department staff can disburse salary. Faculty can view their own salary history.
      </p>
    </div>
  )
}
