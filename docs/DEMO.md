# Viva demo script · 6.4 Faculty Disburse Salary

Before the viva: run `db/run_all.sql` fresh, start backend and frontend, and have two browser
profiles ready (Admin Gmail girishpheonix2004@gmail.com = employee 1 Asha Rao, Faculty Gmail girishkadam2634@gmail.com = employee 5 Sneha Kulkarni).

## 1. Google OAuth with both roles (deliverable 3c)
1. Open http://localhost:5173 → **Sign in with Google** with the **Accounts** Gmail.
   Header shows *Accounts (Admin)*, Disburse and History tabs.
2. In the other profile sign in with the **Faculty** Gmail → only *My salary history*.
3. Explain: `EmployeeOidcUserService` looks the Google email up in `employees`;
   Accounts department → ROLE_ADMIN, Professor titles → ROLE_USER, anyone else refused.
   URL rules in `SecurityConfig` (`/api/faculty/**`, `/api/salary/**` need ADMIN).

## 2. Normal flow (3a)
1. Admin → Disburse tab. Point out *Last paid* and the *paid this month* badge.
2. Filter Department = Electronics, then back to All.
3. Edit Nikhil Joshi's salary (currently *Not set*) → 150000 → Save.
4. Tick Divya Hegde, Karthik Bhat, Priya Das (unpaid for November), set payment date to
   30 Nov 2026 → **Disburse selected** → confirm. Success message shows the total.
5. Leave the date as today → **Select all unpaid this month** → disburse. Everyone with a
   salary set is paid for December; the *paid this month* badges appear.
6. History tab → filter one faculty → new row is there.
7. Faculty profile → refresh → new payment for Sneha Kulkarni visible (step 5 pays her for December).

## 3. Exception flow (3b)
| Do this | Expected |
|---------|----------|
| Tick Meera Iyer with date 30 Nov (already paid), or anyone again after step 5 | 409, nothing paid, list says who and why |
| Disburse with nothing selected | "Select at least one faculty member" |
| Payment date in the future | blocked in the UI and 400 from the API |
| Edit salary to `-5` or `abc` | inline field error; API would give 400 |
| Faculty calls `GET /api/faculty` in the browser address bar | 403 JSON |
| Open `/api/faculty` logged out | 401 JSON "Please log in first" |
| Sign in with a Gmail not in `employees` | back to login with "not a registered employee" |
| Stop MySQL, click anything | 503 "database is not reachable" message, no white screen |
Show that none of these produce a 500 (`GlobalExceptionHandler`).

## 4. "Where would you change…" (3d)
| Change | Place |
|--------|-------|
| New column/table | `db/alter_*.sql` (or new `create_*.sql`) + entity in `backend/.../entity` |
| Who counts as faculty / admin dept | `application.properties` `erp.faculty-titles`, `erp.admin-department` |
| A business rule (e.g. allow 2 payments/month, add deductions) | `SalaryService.disburse` (+ DB unique key in `alter_employee_salary.sql`) |
| New validation on input | annotations on the DTO in `dto/` |
| New endpoint | `controller/` → `service/` → `repository/` |
| New error type/message | `exception/GlobalExceptionHandler` |
| Role rules / who can call what | `security/SecurityConfig`, `EmployeeOidcUserService.roleOf` |
| New screen or button | `frontend/src/components/`, API call in `frontend/src/api.js` |

## Likely questions
- **Why all-or-nothing?** Partial payroll runs are hard to audit; the clerk fixes the list and reruns.
- **Why both service check and DB unique key for "once per month"?** Service gives a friendly
  message; the DB key stops a race when two clerks click at the same time (mapped to 409).
- **Why amount copied into `employee_salary`?** History must not change when salary is edited later.
- **CSRF?** Session cookie login, so POST/PUT need the `X-XSRF-TOKEN` header from the `XSRF-TOKEN` cookie (`api.js`).
