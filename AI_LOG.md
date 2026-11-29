# AI usage log (AI_LOG)

**English** · [Português (Brasil)](AI_LOG.pt-BR.md)

This log records material use of AI in the project. The paired Portuguese document is kept aligned. No API keys, passwords, or other secrets belong here.

## Tools

- GitHub Copilot (Copilot SDK in VS Code).

## Log

### 26/11/2026 — Supabase PostgreSQL configuration

- **Main prompt (summary):** Configure the project to use the team's Supabase PostgreSQL database.
- **What the AI generated:** PostgreSQL datasource configuration using environment variables, dependency changes, and documentation updates.
- **What the team kept:** The Supabase PostgreSQL configuration and the corresponding project documentation.
- **What the team corrected or rejected, and why:** Credentials were kept out of the repository. No unrelated repository integration was added.

### 27/11/2026 — Report API and private email storage

- **Main prompt (summary):** Continue the backend so it can accept reports and store the submitter's email without exposing it in staff-facing data.
- **What the AI generated:** A JSON submission endpoint, UUID protocol generation, JPA mapping, AES-GCM email encryption using an environment key, tests, and documentation.
- **What the team kept:** `POST /api/chamados`, the UUID protocol, separate encrypted email storage, and a response that omits the email. The application connects to Supabase PostgreSQL; automated tests use isolated H2.
- **What the team corrected or rejected, and why:** The earlier SQLite configuration was replaced with Supabase PostgreSQL. Real email-code delivery, photo upload, staff access, and product AI classification were not claimed as implemented.

### 28/11/2026 — Frontend report submission

- **Main prompt (summary):** Connect the existing report form to the real backend and do not present unsupported photo or email features as functional.
- **What the AI generated:** Browser `fetch` submission, success/error feedback, explicit local CORS configuration, and related documentation.
- **What the team kept:** The form submits the API contract and displays the returned protocol; the photo field remains unavailable.
- **What the team corrected or rejected, and why:** The frontend does not claim that a follow-up email is sent. Credentials and encryption keys remain outside version control.

### 29/11/2026 — Demonstration tracking, staff queue, and frontend integration

- **Main prompt (summary):** Integrate the updated multi-screen frontend with the backend, including demonstration tracking and the staff workflow.
- **What the AI generated:** Tracking and staff API routes, HTTP Basic demonstration authentication, frontend API calls and screens, tests, and updated technical documentation.
- **What the team kept:** Protocol lookup with a shared demonstration code, an authenticated staff queue, filters, status/type/priority updates, and short team responses.
- **What the team corrected or rejected, and why:** The shared code and single Basic Auth account were documented as temporary and unsafe for real reports. No SMTP provider, individual codes, Supabase Auth, photo storage, or product AI provider was invented.

### 29/11/2026 — Documentation status review

- **Main prompt (summary):** Update stale project decision and AI-use documents, and identify what remains for a complete MVP apart from AI classification.
- **What the AI generated:** Aligned English and Portuguese decision and AI-use logs describing implemented behavior and known limitations.
- **What the team kept:** Factual records of the current demo, explicit distinction between implementation and production readiness, and a checklist of unmet briefing requirements.
- **What the team corrected or rejected, and why:** Removed a fictional JWT example and corrected claims that the AI had created a local environment file or encryption key; no secrets or unverified team decisions were recorded.

### 29/11/2026 — Per-report follow-up access codes

- **Main prompt (summary):** Replace the shared follow-up code with a distinct code per report, while keeping email mandatory/private and avoiding dependence on email delivery.
- **What the AI generated:** An HMAC-SHA256-derived code based on the report protocol, returned once with the creation response, plus frontend instructions and tests.
- **What the team kept:** The email remains required, encrypted, and unavailable to staff. The submitter saves the protocol and individual code from the confirmation screen; no email is sent.
- **What the team corrected or rejected, and why:** The suggestion to make email optional was rejected by the user. No database schema change or SMTP integration was introduced.

### 29/11/2026 — Gemini classification with human review

- **Main prompt (summary):** Add Gemini suggestions for report type and priority while keeping the email private, requiring staff review, and saving reports if the provider is unavailable.
- **What the AI generated:** Backend Gemini integration with structured output and validation, separate suggested/reviewed values, queue confirmation, configuration, tests, and documentation.
- **What the team kept:** Only title, description, and location are sent to Gemini. Staff must explicitly confirm or change the suggestion before saving; the AI does not change report status. A real request with synthetic report data was verified after correcting the configured model.
- **What the team corrected or rejected, and why:** The email is never included in the provider request. Missing keys, provider failures, and invalid suggestions leave the report available for manual staff classification. No key or other secret was added to the repository.
