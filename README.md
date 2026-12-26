"# PinSoul backend

## Admin dashboard

The frontend dashboard is available at `/admin`. Its data is provided by:

- `POST /admin/login` — signs in with the configured admin credentials and starts a server session.
- `POST /admin/logout` — invalidates the admin session.
- `GET /admin/dashboard` — user/location totals, today's counts, category totals, and the last seven days of activity.
- `GET /admin/recent-activities?limit=8` — recent user events; `limit` must be between 1 and 50.
- `GET /admin/all-users` and `GET /admin/all-locations` — admin table data.

Set a unique `ADMIN_USERNAME`, a strong `ADMIN_PASSWORD`, and `FRONTEND_ORIGIN`
in the backend environment. The application does not provide a default admin
password; startup requires `ADMIN_PASSWORD` to be configured.
Admin data endpoints require the session created by a successful login.

Successful signups, sign-ins, and location saves are recorded in `useractivity`.
The application creates that table and its activity-time index from `schema.sql`
when it starts."
