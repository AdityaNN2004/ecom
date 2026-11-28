# ecom backend

## Required environment variables
| Variable | Purpose |
|---|---|
| `JWT_SECRET` | **Required.** At least 32 characters. The app refuses to start without it. |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Postgres connection (defaults: localhost:5432/ecom, postgres/postgres) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Optional. Creates the first ADMIN user on startup if it doesn't exist (password min 8 chars). |
| `DDL_AUTO`, `SHOW_SQL` | Optional Hibernate settings |

## Notes
- A user's email is the JWT subject, so it can't be changed via `PUT /api/users/{id}`.
- `AuthServiceImplTest` and `OrderServiceImplTest` are plain Mockito unit tests (no database needed).
  `EcomApplicationTests` needs a database.
