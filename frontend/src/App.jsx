import { useEffect, useState } from 'react'
import { api } from './api'
import Login from './components/Login'
import DisbursePanel from './components/DisbursePanel'
import HistoryPanel from './components/HistoryPanel'
import MySalary from './components/MySalary'
import Alert from './components/Alert'

export default function App() {
  const [user, setUser] = useState(undefined) // undefined = loading, null = logged out
  const [error, setError] = useState(null)
  const [tab, setTab] = useState('disburse')
  const loginError = new URLSearchParams(window.location.search).get('loginError')

  useEffect(() => {
    api.me()
      .then(setUser)
      .catch((e) => {
        if (e.status === 401) setUser(null)
        else { setError(e); setUser(null) }
      })
  }, [])

  async function logout() {
    try {
      await api.logout()
    } finally {
      setUser(null)
      window.history.replaceState(null, '', '/')
    }
  }

  if (user === undefined) return <p className="muted center">Loading…</p>
  if (user === null) {
    return (
      <main className="page">
        <Alert message={error?.message} />
        <Login error={loginError} />
      </main>
    )
  }

  const isAdmin = user.role === 'ADMIN'
  return (
    <main className="page">
      <header className="topbar">
        <div>
          <h1>Faculty Salary</h1>
          <span className="muted">Academic ERP</span>
        </div>
        <div className="user">
          <span>{user.name}</span>
          <span className={`role role-${user.role.toLowerCase()}`}>{isAdmin ? 'Accounts (Admin)' : 'Faculty'}</span>
          <button className="button small" onClick={logout}>Log out</button>
        </div>
      </header>

      {isAdmin ? (
        <>
          <nav className="tabs">
            <button className={tab === 'disburse' ? 'active' : ''} onClick={() => setTab('disburse')}>Disburse</button>
            <button className={tab === 'history' ? 'active' : ''} onClick={() => setTab('history')}>History</button>
          </nav>
          {tab === 'disburse' ? <DisbursePanel /> : <HistoryPanel />}
        </>
      ) : (
        <MySalary />
      )}
    </main>
  )
}
