# Academic ERP - Faculty Disburse Salary (Use case 6.4)

ESD (CSE513B) mini project, MT2026028.

This is the salary module of the Academic ERP. Someone from the Accounts department logs in with Google, can change a faculty member's salary, and pays out one month's salary to one or more faculty at a time. Faculty can log in too, but they only see their own salary history.

## Tech used

- Backend: Spring Boot 3.5 (Java 21), Spring Security with Google OAuth2 login, Spring Data JPA
- Database: MySQL 8
- Frontend: React 19 with Vite

## Roles

Login is with Google. The email you log in with is matched against the `employees` table.

- **Admin** - an employee in the Accounts department. Can see the faculty list, edit salaries, disburse salary and see everyone's payment history.
- **User** - an employee with a faculty title (Professor, Associate Professor, Assistant Professor). Can only see their own salary history.
- Any other Google account is not allowed in.

The admin department and faculty titles are set in `application.properties` (`erp.admin-department`, `erp.faculty-titles`).

Some rules I added for disbursing:
- salary has to be more than 0
- a faculty member can only be paid once per month
- if one person in the selection can't be paid, nothing is paid (all or nothing)

## Project structure

```
db/         SQL scripts (create, alter, insert) and run_all.sql
backend/    Spring Boot app (entity, repository, service, controller, dto, security, exception)
frontend/   React app (src/api.js has all the API calls, src/components has the screens)
```

## Requirements

Java 21, Maven, Node.js 20.19 or newer, MySQL 8.

## How to run

### 1. Database

```powershell
cd db
mysql -u root -p -e "source run_all.sql"
```

This creates the `academic_erp` database with all tables and sample data. The Google emails for the admin (employee 1, Accounts) and the faculty user (employee 5) are in `db/insert_employees.sql`, change them to your own accounts if needed.

### 2. Google OAuth

In Google Cloud Console, go to APIs & Services > Credentials and create an OAuth client ID (Web application).
- Authorised JavaScript origin: `http://localhost:5173`
- Authorised redirect URI: `http://localhost:8080/login/oauth2/code/google`
- Add both Gmail accounts as test users on the consent screen.

### 3. Backend

The DB password and Google client id/secret go in a local file that is git-ignored, so they don't get pushed.

```powershell
cd backend
Copy-Item src\main\resources\application-local.properties.example src\main\resources\application-local.properties
notepad src\main\resources\application-local.properties
```

Fill in your MySQL password, client id and client secret, save, then:

```powershell
mvn spring-boot:run
```

The backend runs on http://localhost:8080.

### 4. Frontend

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 and sign in with Google. Vite forwards `/api` calls to the backend.

## API

| Method | Path | Who |
|--------|------|-----|
| GET | /api/me | logged in |
| GET | /api/me/salary | logged in |
| GET | /api/departments | Admin |
| GET | /api/faculty?departmentId= | Admin |
| PUT | /api/faculty/{id}/salary | Admin |
| POST | /api/salary/disburse | Admin |
| GET | /api/salary/history?employeeId= | Admin |
| POST | /api/logout | logged in |

Errors come back as JSON with `status` and `message` (400 for bad input, 403 for wrong role, 404 not found, 409 for things like already paid this month).

## Tests

There are API tests for the normal and error cases in `SalaryApiTest.java` (18 tests) and tests for the email to role mapping in `RoleMappingTest.java` (4 tests). They need MySQL running and use a separate `academic_erp_test` database.

```powershell
cd backend
$env:DB_PASSWORD="yourpassword"
mvn test
```
