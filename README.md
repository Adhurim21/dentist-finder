# DentFind

A demo web app for finding a dentist who takes your insurance and booking a visit
without having to call or text the office.

> **This is a demo.** All dentists, clinics, patients, phone numbers and insurance plans are fictional,
> and no real appointments are made. Any resemblance to real people or businesses is a coincidence.

**Built with:** Spring Boot (Java 17), PostgreSQL, React (Vite, TypeScript), Docker

![Home page](docs/screenshots/home.png)

## For patients

### Search by city, insurance and specialty
Every result shows the open days up front. Filter by date or "available today", and sort by soonest.

![Search results with filters](docs/screenshots/search.png)

### Pick a time and add a note
![Picking a time](docs/screenshots/pick-time.png)

### Your search carries into the booking
The specialty and insurance you searched for are filled in for you, and the dentist sees them.

![Reviewing a booking](docs/screenshots/review-booking.png)

### Dentist profiles
![Dentist profile and booking](docs/screenshots/profile.png)

### Manage your appointments
Reschedule, edit your note or cancel online.

![Patient appointments](docs/screenshots/appointments.png)

## For dentists

### Dashboard
![Dentist dashboard](docs/screenshots/dashboard.png)

### Cancel with a reason the patient can see
![Cancelling with a reason](docs/screenshots/cancel-reason.png)

### Add slots in bulk and remove the ones you don't want
![Schedule with open slots](docs/screenshots/schedule.png)

## Run it

1. Copy `.env.example` to `.env` and fill in the values.
2. Start the backend and database: `docker compose up -d --build`
3. Start the frontend: `cd frontend && npm install && npm run dev`, then open http://localhost:5173

## Demo data

With the `dev` profile (the default in `docker-compose.yml`), an empty database is filled with demo dentists,
insurance plans and open slots. A dev-only job keeps the slots stocked for the next two weeks.

These accounts and this password are for local development only.

| Role | Email | Password |
|---|---|---|
| Patient | `patient01@dentfind.dev` | `Password123!` |
| Dentist | `dentist02@dentfind.dev` | `Password123!` |

## Tests

```sh
set -a; . ./.env; set +a
./mvnw test
```

## Design decisions

- Slot times are the clinic's local time, checked against the time zone of its state.
- Cancelled appointments are kept as history.
- Deleting a patient account removes their details from past appointments.
- Access tokens last 15 minutes, and repeated failed logins are locked out.
- Notes and cancellation reasons are sent in the request body, not the web address.

## Known limits

- No password reset.
- Dentists are not verified.
- No database migrations yet, so it is not ready for production.
