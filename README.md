# DentFind

A demo project for finding dentists, viewing their open appointment slots and booking visits.
Patients search and book; dentists manage their schedule, appointments, patients and notes.

**Stack:** Spring Boot (Java 17) and PostgreSQL on the backend, React (Vite, TypeScript) on the frontend.

## Run it

1. Copy `.env.example` to `.env` and fill in the values.
2. Start the backend and database: `docker compose up -d --build`
3. Start the frontend: `cd frontend && npm install && npm run dev`, then open http://localhost:5173

## Demo data

With the `dev` profile (the default in `docker-compose.yml`), an empty database is filled with demo dentists,
insurance plans and open slots. A dev-only job keeps the slots stocked for the next two weeks.

> **All doctors, clinics, patients, phone numbers and insurance plans in the demo data are fictional.**
> Any resemblance to real people or businesses is a coincidence. The demo accounts and password are for local
> development only.
