# Payroll Management System (Full Stack: React + Spring Boot)

Covers the 6 steps: employee registration → attendance → salary calculation → review/approval → payslips → payment tracking.

## Run
**Backend** (Java 17+, Maven) — http://localhost:8080
```
cd backend
mvn spring-boot:run
```
H2 file database is created in `backend/data/`; console at /h2-console (jdbc:h2:file:./data/payroll, user `sa`, no password). 5 sample employees are seeded.

**Frontend** (Node 18+) — http://localhost:5173
```
cd frontend
npm install
npm run dev
```

## Logins
| User | Password | Role |
|---|---|---|
| hr | hr123 | HR: edits employees/attendance, calculates, submits, records payments |
| manager | manager123 | Manager: approves or sends back payroll (read-only elsewhere) |

## Workflow
1. Employees: add ID, department, designation, salary structure (basic, HRA, allowances, PF %, tax %).
2. Attendance: pick a month; enter working days, present, absent (unpaid), approved leave (paid), overtime hours.
3. Payroll runs: HR clicks "Calculate payroll" for the month (every active employee needs attendance).
4. HR reviews the draft, then "Send for approval". Manager approves or sends it back.
5. After approval, each employee's payslip is available (printable).
6. Payments: HR records payment date, amount, reference, and status (Paid / Failed).

## Salary rules (edit in `PayrollService.buildPayslip`)
- Gross = basic + HRA + allowances + overtime
- Overtime = (basic ÷ working days ÷ 8) × 1.5 × overtime hours
- Loss of pay = (basic + HRA + allowances) ÷ working days × absent days
- PF = basic × PF %; Tax = (gross − loss of pay) × tax %
- Net = gross − loss of pay − PF − tax

## REST API
| Method | Path | Who |
|---|---|---|
| POST | /api/auth/login | all |
| GET/POST/PUT/DELETE | /api/employees | GET all, writes HR |
| GET/POST | /api/attendance?month=YYYY-MM | GET all, POST HR |
| GET/POST | /api/payroll/runs | GET all, POST HR |
| POST | /api/payroll/runs/{id}/submit | HR |
| POST | /api/payroll/runs/{id}/approve, /reject | Manager |
| GET | /api/payroll/runs/{id}/payslips, /api/payslips/{id} | all |
| POST | /api/payments/{payslipId} | HR (run must be approved) |

## Production notes
Replace the demo login with Spring Security + JWT and a users table, switch H2 to MySQL/PostgreSQL, and add audit logging.
