# Database

One MySQL 8 server with one schema per service. `infrastructure/mysql/init.sql` creates all eight schemas
and grants the `budgetx` account access on the first start of an empty `mysql_data` volume. Tests use
in-memory H2 in MySQL mode.

## Schema

| Schema | Table | Key columns | Indexes / constraints |
|---|---|---|---|
| budgetx_users | `users` | user_id, full_name, email, password_hash, phone, date_of_birth, gender, occupation, monthly_salary, risk_profile, created_at, updated_at | unique email, unique phone |
| budgetx_emi | `emis` | emi_id, user_id, loan_name, lender_name, loan_type, principal_amount, interest_rate, tenure_months, emi_amount, start_date, end_date, status | `idx_emis_user_status (user_id, status)` |
| budgetx_expense | `expense_categories` | category_id, name, description, essential | unique name; 15 rows seeded |
| budgetx_expense | `expenses` | expense_id, user_id, category_id → expense_categories, amount, description, note, expense_date, payment_method, created_at, updated_at | `idx_expenses_user_date (user_id, expense_date)` |
| budgetx_expense | `day_notes` | day_note_id, user_id, note_date, note, updated_at | `uk_day_notes_user_date` |
| budgetx_expense | `daily_budget_settings` | user_id (PK), monthly_savings_goal | |
| budgetx_budget | `overspend_alerts` | id, user_id, alert_year, alert_month, over_by, created_at | unique (user_id, alert_year, alert_month): one alert per month even with parallel consumers |
| budgetx_ai | `safety_nets` | user_id (PK), emergency_savings, dependents, has_term_insurance, has_health_insurance, updated_at | |
| budgetx_ai | `guidance` | id, user_id, created_at, ai_called, mode, payload (LONGTEXT JSON) | index (user_id, created_at) |

Money is `DECIMAL` (12,2 or 14,2). There are no foreign keys between schemas: services refer to users by `user_id`.

## Migrations

No migration tool yet. Hibernate creates and alters tables (`spring.jpa.hibernate.ddl-auto: update`).
expense-service seeds categories from `data.sql` on every start, and `INSERT IGNORE` keeps that idempotent.
Destructive changes (renames, drops) need manual SQL. Adding Flyway is on the [plan](plan.md).

## Backups

Data lives in the `mysql_data` Docker volume. `deploy/backup.sh` dumps all eight BudgetX schemas
(`--single-transaction`) to `~/budgetx-backups/`, keeps the newest 14, and has the restore command at the top.
Schedule it with cron (see [deploy/README.md](../deploy/README.md#backups)). The dumps stay on the VM, so copying
them off it is still to do. The script was dry-run locally against a stand-in `docker`; it hasn't run on a real
server yet.
