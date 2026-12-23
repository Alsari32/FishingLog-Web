# FishingLog-Web

[![Tests](https://github.com/Alsari32/FishingLog-Web/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/Alsari32/FishingLog-Web/actions/workflows/tests.yml)

**Live site:** https://fishing-log-web.vercel.app/login
(The first visit can take about a minute while the free server wakes up.)

A web app for logging fishing trips and catches. Create an account, record where you went and what
you caught, mark the spot on a map, and see which places and baits work best.

It is the web version of my desktop app, [FishingLog](https://github.com/Alsari32/FishingLog).

![The trip list, with a card for each trip](docs/trips.png)

![The stats page, with totals and a chart of fish by species](docs/stats.png)

## Features

- Accounts, so each person only sees their own trips
- Add, edit and delete trips, with any number of fish on each
- Mark a trip's spot by clicking a map or searching for a place
- Write notes on a trip, and search all trips by place, fish, bait or notes
- Stats: totals, best location, best bait, biggest fish, a species chart and a map of every spot
- Download your data, change your password or delete your account
- Works on phones, with only a keyboard, and with screen readers

## Built with

| Part | Tools |
|---|---|
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA |
| Database | PostgreSQL, with Flyway for table changes |
| Frontend | React, TypeScript, Vite, React Router, React Leaflet, Recharts |
| Tests | JUnit, Mockito and MockMvc, run by GitHub Actions on every push |

## How it works

```
Browser ──> React app ──/api──> Spring Boot ──> PostgreSQL
                                     └──> OpenStreetMap place search
```

- React calls `/api/...`, which is forwarded to the backend. The browser only talks to one site, so
  the login cookie works without any cross-site setup.
- Logins are a session cookie that JavaScript can't read, with CSRF protection on every change.
  Passwords are hashed with BCrypt.
- The backend looks up trips by their id and their owner together, so another user's trip gives the
  same 404 as one that doesn't exist.
- Place searches go through the backend, which saves the answers and sends at most one search per
  second, as OpenStreetMap asks.

| Request | What it does |
|---|---|
| `POST /register`, `POST /login`, `POST /logout` | Create an account, log in, log out |
| `GET /me` | Who is logged in |
| `GET /me/export` | Download everything saved about you |
| `POST /me/password`, `POST /me/delete` | Change your password, delete your account |
| `GET /trips`, `POST /trips` | List your trips, add one |
| `GET /trips/{id}`, `PUT /trips/{id}`, `DELETE /trips/{id}` | See, edit or delete a trip |
| `GET /stats` | Totals and bests |
| `GET /places?query=` | Find a place on the map |

## Security

- Limits on requests, logins, new accounts and place searches for each visitor, and on password
  guesses for each account
- Limits on the size of a request, the length of every text, and the trips in one account
- Database queries never contain text from users, and React shows that text without running it
- A strict Content Security Policy, so the browser refuses scripts from anywhere else
- On the live site, the backend only answers requests that come through the website

The tests in `ProtectionTest` attack the API to check these.

## Run it on your computer

You need Java 21, Node.js 22.22 or newer, and PostgreSQL with a user named `postgres`.

1. Create two databases, one for the app and one for the tests:

   ```sql
   CREATE DATABASE fishinglog;
   CREATE DATABASE fishinglog_test;
   ```

2. Set the `DB_PASSWORD` environment variable to your PostgreSQL password.

3. Start the backend. It creates the tables by itself.

   ```
   cd backend
   ./mvnw spring-boot:run
   ```

4. In a second terminal, start the frontend and open http://localhost:5173.

   ```
   cd frontend
   npm install
   npm run dev
   ```

On Windows, use `.\mvnw.cmd` instead of `./mvnw`. On Mac or Linux, run `chmod +x mvnw` first if the
command is refused.

To run the tests, use `./mvnw test` in `backend`. They only touch the `fishinglog_test` database.
