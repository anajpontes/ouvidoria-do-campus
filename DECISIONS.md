# Project decisions

**English** · [Português (Brasil)](DECISIONS.pt-BR.md)

This log records decisions and the implementation boundaries that matter for the project demo. The paired Portuguese document is kept aligned.

## 26/11/2026 — Back-end and database stack

- **Decision:** Use Java 17 with Spring Boot for the API, a static HTML/CSS/JavaScript frontend, and Supabase-hosted PostgreSQL. Hibernate validates the database schema and does not create or alter it.
- **Alternatives considered:** Keep the earlier SQLite setup.
- **Rationale:** The team selected Supabase PostgreSQL and needed the application backend to use the database already integrated by the team.

## 26/11/2026 — Private follow-up information (initial decision)

- **Decision:** The initial plan was to make email optional and use it to deliver an individual follow-up code. This plan was superseded on 27/11 when email became required, and email delivery was not implemented.
- **Alternatives considered:** No email follow-up, or email-based code verification.
- **Rationale:** Keep contact details separate from the staff-facing report data while the follow-up approach was being defined.

## 27/11/2026 — Required email on report submission

- **Decision:** Require an email to submit a report and store it separately from the staff-facing report, encrypted with AES-GCM. The API does not return the email.
- **Alternatives considered:** Keep email optional or store it with the report fields visible to staff.
- **Rationale:** Protect the contact detail while enabling a future follow-up mechanism.

## 28/11/2026 — Real report submission in the frontend

- **Decision:** Connect the report form to `POST /api/chamados` and show the protocol returned by the backend. Keep photo upload disabled because storage is not integrated.
- **Alternatives considered:** Leave submission disabled, accept a photo that cannot be stored, or represent email delivery as available.
- **Rationale:** Make report creation real without claiming unsupported features.

## 29/11/2026 — Demonstration tracking and staff queue

- **Decision:** Add protocol lookup with a per-report access code displayed once after submission, and protect the staff queue with environment-configured HTTP Basic credentials. Keep the required email encrypted and hidden from staff. The queue supports filtering and updating status, type, priority, and a short team response.
- **Alternatives considered:** Wait for an email provider and production authentication before implementing any tracking or staff workflow.
- **Rationale:** Provide tracking without depending on email delivery, which is not configured. The code is generated from the report protocol using a key derived from the stable encryption key; the submitter must save it. HTTP Basic remains a demonstration control, not production authentication.

## 29/11/2026 — MVP boundaries before Gemini integration

- **Decision:** The current demo uses manually entered/reviewed type and priority; AI classification is not implemented. The submitter must provide an email, which is always kept private from staff. The individual tracking code is shown once and cannot be recovered if lost.
- **Alternatives considered:** Integrate an AI provider and individual email verification before the demo, or clearly expose the current limitations.
- **Rationale:** Do not imply that AI, email delivery, or production-ready authentication exists. The team may still evaluate whether an AI classifier is feasible.

## 29/11/2026 — Accepted privacy-scope deviation for the coursework MVP

- **Decision:** Keep email required, encrypted, and private from staff. Do not add an identified-versus-less-personal visibility choice to this demo; record this as an accepted deviation from requirement 6 of the project brief.
- **Alternatives considered:** Implement a visibility choice, which would require changing the agreed email/privacy behavior and defining what information staff can see.
- **Rationale:** The user confirmed that email must remain required and private. The deviation is explicit for the course demonstration; the brief's visibility-choice requirement is not claimed as implemented.

## Gemini classifier integration

- **Decision:** Send only title, description, and location to Gemini for type and priority suggestions. Never send email. Disclose this processing in the form and keep suggestions separate from reviewed fields; staff may accept or change the prefilled values but must explicitly confirm before saving a review. AI does not change status or close reports.
- **Types and priorities:** Reuse the queue values (`Equipamento de sala`, `Elétrico`, `Limpeza`, `Acessibilidade`, `Hidráulica`, and `Sem classificação`) and priorities (`Alta`, `Média`, `Baixa`, and `Não definida`). High means immediate safety risk or major disruption; medium means relevant impact; low means a localized issue without immediate risk; “Não definida” means there is not enough information.
- **Failure or missing key:** Save the report normally without a suggestion and leave classification to staff.
- **Rationale:** Implement the brief's AI suggestion without automating staff decisions or blocking reports when an external provider is unavailable.
