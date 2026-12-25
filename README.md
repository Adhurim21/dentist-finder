# DentFind

A demo web app for finding a dentist who takes your insurance and booking a visit
without having to call or text the office.

> **This is a demo.** All dentists, clinics, patients, phone numbers and insurance plans are fictional,
> and no real appointments are made. Dentist photos are AI-generated. Any resemblance to real people or businesses is a coincidence.

**Built with:** Spring Boot (Java 17), PostgreSQL, React (Vite, TypeScript), Docker

[![Home page](docs/screenshots/home.png)](docs/tour/1.md)

**[Take the screenshot tour →](docs/tour/1.md)** (12 steps, from searching to a cancelled visit)

- **As a patient:** [Start with what matters](docs/tour/1.md) → [Compare who has time](docs/tour/2.md) → [Get to know the dentist](docs/tour/3.md) → [Pick a time](docs/tour/4.md) → [Check before you confirm](docs/tour/5.md) → [Manage your visits](docs/tour/6.md)
- **As a dentist:** [Set up your practice](docs/tour/7.md) → [Open up time](docs/tour/8.md) → [See the day at a glance](docs/tour/9.md) → [Know your patients](docs/tour/10.md) → [Plans change](docs/tour/11.md)
- **Back to the patient:** [The patient is not left guessing](docs/tour/12.md)

## Highlights

- 🔎 Search by city, insurance and specialty, with open days shown on every result
- 📅 Book, reschedule or cancel online, no phone call needed
- 📝 The dentist sees why you're coming and which insurance you'll use
- 💬 Cancellations come with a reason, from either side
- 🕒 Appointment times follow the clinic's time zone
- 🔐 Short-lived sign-in tokens and lockout after repeated failed logins

## Also included

- Patients can reschedule, edit their note and view their history.
- Dentists get a dashboard, add open slots in bulk and edit their public profile.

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
