# [Ouvidoria do Campus]

**English** · [Português (Brasil)](README.pt-BR.md)

Fill in this README and keep it up to date. It is part of the delivery and must remain at the **root** of the repository, together with `DECISIONS.md` and `AI_LOG.md` (and their Portuguese versions: `README.pt-BR.md`, `DECISIONS.pt-BR.md` and `AI_LOG.pt-BR.md`).

Project documentation must be written in **English** (this file is the main version), with a **Portuguese version** alongside. Keep both versions in sync.

Create, inside the repository, the **folders for each part of the project** you will develop (for example, `/backend`, `/frontend`, `/docs`). How you organize them is the team's choice — describe it in [Folder structure](#folder-structure).

On the first day, add the instructor as a repository collaborator, using the email **adrianoanschau@gmail.com**.

## Team

- **Class:** TDS — mixed groups 6570, 6756, and 6863
- **Tech Lead:**
- **Presentation lead:**
- **Members:**
  - Ana Julia — GitHub
  - Vinicius Esteves — GitHub
  - Thomas — GitHub

## Theme / area

Campus infrastructure desk (Ouvidoria do campus) — campus life and community

## Problem

(what problem you are solving, and for whom)

## Solution

(what the application does and what the MVP covers)

## Stack

- Back-end: Java 17 and Spring Boot.
- Front-end: HTML and CSS.
- Database: PostgreSQL hosted on Supabase.

## Folder structure

Describe how the repository is organized. Adjust the example below to the team's choice.

```text
/
├── README.md
├── README.pt-BR.md
├── DECISIONS.md
├── DECISIONS.pt-BR.md
├── AI_LOG.md
├── AI_LOG.pt-BR.md
├── backend/
├── frontend/
└── docs/
```

## How to run

### Prerequisites

- Java 17.
- A Supabase project with PostgreSQL access.
- Database connection details from the Supabase dashboard. Keep credentials out of the repository.

### Back-end

Copy `backend/.env.example` to `backend/.env` and set both `SUPABASE_DB_PASSWORD` and
`FOLLOW_UP_EMAIL_ENCRYPTION_KEY` in the local `.env` file. The encryption key must be
Base64-encoded and decode to 32 bytes. Keep the same key for existing encrypted email data.
The `.env` file is ignored by Git; do not commit or share it.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Spring Boot loads the local `.env` file when starting from the `backend` directory. The Supabase **Session Pooler** URL and username have defaults in `application.properties`; override them with environment variables only if your connection details differ.

Before starting the backend for the first time, confirm with the database owner that the schema script is approved and check whether the tables already exist. If approved and absent, run [docs/sql/001_create_ouvidoria_tables.sql](docs/sql/001_create_ouvidoria_tables.sql) once from the Supabase SQL Editor. Hibernate is set to `validate` and will not create or alter tables.

### Front-end

Start the backend with the required Supabase credentials and encryption key, then serve the static frontend from the repository root:

```powershell
python -m http.server 5500 --directory frontend
```

Open `http://localhost:5500`. The form sends a JSON `POST` to `http://localhost:8080/api/chamados` and displays the returned protocol. Photo upload, email delivery, and code-based tracking are not available yet. CORS allows `http://localhost:5500`, `http://127.0.0.1:5500`, and `http://localhost:3000`; the opaque `null` origin is intentionally rejected.

## CI/CD

The current GitHub Actions workflow only checks out the repository and prints a message on pushes to `main`; automated build and test checks are not configured yet.

## Deploy

(where the application is published, if applicable; or note that automatic deploy has not been set up yet)

## Links

- **Repository:**
- **Deploy (if any):**
- **Board / GitHub project (if any):**
