# Academic ERP · Use case 6.4 Faculty Disburse Salary

An Accounts department employee logs in with Google, edits faculty salaries, and disburses
one month's salary to one faculty member or a selection of them. Faculty log in and see
only their own salary history.

| Role | Who | Can do |
|------|-----|--------|
| ADMIN | employee in the **Accounts** department | list faculty, edit salary, disburse, view all history |
| USER  | employee with a faculty title (Professor, Associate/Assistant Professor) | view own salary history |
| — | any other Google account | refused at login |

## Stack
Spring Boot 3.5 (Java 21) · Spring Security OAuth2 login · Spring Data JPA · MySQL 8 · React 19 + Vite

## Folder map (where to change what)
```
db/                     create_*.sql, alter_*.sql, insert_*.sql, run_all.sql
backend/
  entity/               JPA mapping of departments, employees, employee_salary
  repository/           queries (faculty list, already-paid check, history)
  service/SalaryService business rules: all-or-nothing disburse, one payment per month, salary > 0
  service/ErpProperties which department is admin, which titles are faculty (application.properties)
  controller/           REST endpoints (/api/faculty, /api/salary/..., /api/me)
  dto/                  request/response shapes + validation annotations
  exception/            GlobalExceptionHandler: every expected error -> 400/403/404/409 JSON
  security/             Google login, email -> role mapping, URL rules, CSRF
frontend/src/
  api.js                all HTTP calls, CSRF header, error parsing
  components/           DisbursePanel (main screen), HistoryPanel, MySalary, Login
```

## Prerequisites
Java 21, Maven 3.9+, Node.js 20.19+ (or 22.12+), MySQL 8.

## Run it

1. **Database**
   ```
   cd db
   mysql -u root -p < run_all.sql
   ```
   The demo Gmail accounts are in `db/insert_employees.sql`
   (employee 1 = Accounts/Admin, employee 5 = Faculty/Normal User). Already set to your two accounts.

2. **Google OAuth client** (Google Cloud Console → APIs & Services → Credentials →
   Create OAuth client ID → Web application)
   - Authorised JavaScript origin: `http://localhost:5173`
   - Authorised redirect URI: `http://localhost:8080/login/oauth2/code/google`
   - On the OAuth consent screen, add both Gmail accounts as test users.

3. **Backend**
   ```
   cd backend
   Copy `src/main/resources/application-local.properties.example` to
   `application-local.properties` in the same folder and fill in your DB password and Google
   client id/secret. It is git-ignored, so secrets never get pushed. Then:
   ```
   mvn spring-boot:run
   ```
   (Environment variables `DB_USERNAME`, `DB_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` also work.)
   Building a jar with `mvn package` also runs the tests, which need MySQL; add `-DskipTests` to skip them.

4. **Frontend**
   ```
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173 and sign in.

## Tests
`backend/src/test/.../SalaryApiTest.java` has 18 API tests (normal and exception flows) and
`RoleMappingTest.java` has 4 tests of the Google email → role mapping.
They need a local MySQL; they rebuild a separate `academic_erp_test` database from `db/`.
```
cd backend
DB_USERNAME=root DB_PASSWORD=yourpassword mvn test
```

## API
| Method | Path | Role | Errors |
|--------|------|------|--------|
| GET | /api/me | any | 401 |
| GET | /api/me/salary | any | 401 |
| GET | /api/departments | ADMIN | 401, 403 |
| GET | /api/faculty?departmentId= | ADMIN | 400 bad id, 404 unknown department |
| PUT | /api/faculty/{id}/salary `{salary}` | ADMIN | 400 salary ≤ 0, 404 unknown, 409 not faculty |
| POST | /api/salary/disburse `{employeeIds, paymentDate?, description?}` | ADMIN | 400 empty/future date, 404 unknown id, 409 already paid this month / not faculty / no salary |
| GET | /api/salary/history?employeeId= | ADMIN | 404 |
| POST | /api/logout | any | — |

Every endpoint also returns 405 for a wrong HTTP method, 404 for an unknown path, 403 if the
CSRF token is missing, and 503 if the database is down. All errors share one JSON shape
(`status`, `message`, optional `details`).
