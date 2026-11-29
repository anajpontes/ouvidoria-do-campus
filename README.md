# Ouvidoria do Campus

**English** · [Português (Brasil)](README.pt-BR.md)

A campus-infrastructure reporting MVP built with Java 17, Spring Boot, a static HTML/CSS/JavaScript frontend, and Supabase PostgreSQL.

## Team

- **Class:** TDS — mixed groups 6570, 6756, and 6863
- **Tech lead:** Vinicius Esteves
- **Presentation lead:** Ana Júlia Pontes
- **Members:** Ana Julia Pontes (`anajpontes`), Vinicius Esteves (`akiyx45`), and Thomas (`thomasmchaves-ctrl`)

## Problem and solution

Campus infrastructure problems can be reported informally and then become difficult to track. This application lets a student or staff member submit a report with a title, description, campus location, and email kept private from the staff queue.

## Current demonstration scope

- Submit a report to `POST /api/chamados`; the backend saves it in Supabase PostgreSQL and returns a protocol.
- Store the required email separately and encrypted with AES-GCM.
- Track a report using its protocol and a **unique access code** shown once after submission. No email is sent; the submitter must save both values.
- Sign in to the staff queue with a demonstration account configured on the backend. Staff can filter reports and update status, reviewed type/priority, and a short response. The email is not returned by the staff API.
- The backend can request Gemini type/priority suggestions using only the title, description, and location. The form discloses this processing; email is never sent to the AI. The queue pre-fills suggestions but requires explicit staff confirmation before saving type and priority; AI never changes status or routing.
- Status values: `RECEBIDO`, `EM_ANDAMENTO`, and `RESOLVIDO`.

This is an academic demonstration, not a production-ready release. Email-code delivery, Supabase Auth, and photo upload are not implemented. AI classification requires a configured Gemini API key; without a key, on provider failure, or on an invalid response, the report is still saved and staff classify it manually. Every AI suggestion requires human review. Email is required and always kept private from staff; no alternative visibility mode is offered. This policy was explicitly accepted as a deviation from requirement 6 of the brief for this demo. The individual access code is not emailed and cannot be recovered if lost. The staff demonstration credentials must not be used to protect real reports.

## Repository structure

```text
/
├── README.md and README.pt-BR.md
├── DECISIONS.md / DECISIONS.pt-BR.md
├── AI_LOG.md / AI_LOG.pt-BR.md
├── backend/   Spring Boot API, JPA entities, and tests
├── frontend/  Static HTML, CSS, and JavaScript screens
├── docs/      Briefing, API contract, continuity guides, and SQL proposals
└── .github/   GitHub Actions workflow
```

## Run locally

### Prerequisites

- Java 17 or newer.
- A Supabase PostgreSQL project with the reviewed schema.
- Python 3 for serving the static frontend.

### Backend

From `backend`, copy `.env.example` to `.env` and set the local values:

- `SUPABASE_DB_PASSWORD`
- `FOLLOW_UP_EMAIL_ENCRYPTION_KEY` — Base64 encoding of exactly 32 random bytes; keep it stable to decrypt existing records.
- `OUVIDORIA_ADMIN_USER` and `OUVIDORIA_ADMIN_PASSWORD` — demonstration staff credentials.
- `FRONTEND_ORIGINS` — comma-separated exact browser origins; defaults cover the local frontend.
- `GEMINI_API_KEY` — optional, to enable Gemini suggestions; set it as a hosting-provider secret. `GEMINI_MODEL` is optional and defaults to `gemini-3.5-flash-lite`.

Never commit or share `.env`, passwords, or encryption keys. The committed `.env.example` contains placeholders only.

To generate an encryption key in PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Paste the generated value only into the local `.env` file. Then run:

```powershell
.\mvnw.cmd spring-boot:run
```

Do not run a SQL proposal until the database owner confirms it is approved and required. Hibernate uses `ddl-auto=validate`; it does not create or alter the schema.

### Tests

Tests use an isolated H2 database and test-only credentials; they do not write to Supabase:

```powershell
.\mvnw.cmd test
```

In addition to automated tests, the end-to-end flow was manually validated against the configured Supabase project: submission, individual-code tracking, authenticated staff queue, filtering, updating, and checking the final result. Synthetic data was used, and no email was sent.

### Frontend

From the repository root:

```powershell
python -m http.server 5500 --directory frontend
```

Open `http://localhost:5500`. The API address is configured by the `api-base-url` meta tag in each HTML page. For a hosted frontend, set it to the HTTPS backend URL and configure that exact frontend origin in `FRONTEND_ORIGINS`.

## Deployment

The project is not deployed yet. For a class presentation, Render can host the frontend as a Static Site and the backend as a Docker Web Service; Supabase remains the database. Render's Docker runtime supports JVM applications such as this Spring Boot backend ([Docker on Render](https://render.com/docs/docker), [Static Sites](https://render.com/docs/static-sites)).

For the backend, create a Web Service from the repository with `backend` as the root directory and `Dockerfile` as the Dockerfile path. Configure `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME`, `SUPABASE_DB_PASSWORD`, `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`, `OUVIDORIA_ADMIN_USER`, `OUVIDORIA_ADMIN_PASSWORD`, and `FRONTEND_ORIGINS` as Render environment variables. Add `GEMINI_API_KEY` if AI suggestions should be enabled. Never put secret values in Git.

For the frontend, create a Static Site with `frontend` as the root directory and `.` as the publish directory. After both services have their public URLs, set the `api-base-url` meta tag on every frontend page to the backend's HTTPS URL, then set `FRONTEND_ORIGINS` to the exact frontend origin.

Use synthetic data only while the demonstration staff login is enabled. Render's free web services spin down after 15 minutes without traffic and can take about a minute to start again, so open and test the site shortly before presenting. Do not use this deployment for real reports.

## CI

GitHub Actions runs the backend build and tests plus frontend ESLint on pull requests and pushes to `main`. The demonstration branch is on the remote; a pull request is still needed to run the CI check.
