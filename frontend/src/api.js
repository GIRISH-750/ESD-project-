// Small fetch wrapper: sends the session cookie and CSRF header, and turns error
// responses from the backend (ApiError JSON) into a thrown ApiError the UI can show.

export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? 'http://localhost:8080'
export const LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`

export class ApiError extends Error {
  constructor(status, message, details) {
    super(message)
    this.status = status
    this.details = details ?? {}
  }
}

function csrfToken() {
  const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/)
  return match ? decodeURIComponent(match[1]) : ''
}

async function request(method, path, body) {
  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (method !== 'GET') headers['X-XSRF-TOKEN'] = csrfToken()

  let res
  try {
    res = await fetch(path, {
      method,
      headers,
      credentials: 'include',
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Is the backend running on port 8080?')
  }

  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (res.status === 401 && path !== '/api/me') {
    // Session expired while using the app: reload so the login screen shows.
    window.location.reload()
  }
  if (!res.ok) {
    throw new ApiError(res.status, data?.message ?? `Request failed (${res.status})`, data?.details)
  }
  return data
}

export const api = {
  me: () => request('GET', '/api/me'),
  mySalary: () => request('GET', '/api/me/salary'),
  logout: () => request('POST', '/api/logout'),
  departments: () => request('GET', '/api/departments'),
  faculty: (departmentId) =>
    request('GET', departmentId ? `/api/faculty?departmentId=${departmentId}` : '/api/faculty'),
  updateSalary: (employeeId, salary) =>
    request('PUT', `/api/faculty/${employeeId}/salary`, { salary }),
  disburse: (employeeIds, paymentDate, description) =>
    request('POST', '/api/salary/disburse', {
      employeeIds,
      paymentDate: paymentDate || null,
      description: description || null,
    }),
  history: (employeeId) =>
    request('GET', employeeId ? `/api/salary/history?employeeId=${employeeId}` : '/api/salary/history'),
}

export const formatMoney = (n) =>
  n == null ? '' : '₹' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export const today = () => {
  const d = new Date()
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10)
}
