# Backend and Supabase contract — demonstration status

> **Status:** the routes below are implemented for the local demonstration. Tracking uses a unique per-report code, but the staff login is not production-grade. The Supabase schema still requires confirmation by its owner.

## Context and requirements

The backend uses Java 17, Spring Boot, Spring Data JPA, and Supabase PostgreSQL. Reports contain a title, description, and location; email is required, AES-GCM encrypted, and stored separately. The staff API does not return the email.

The project brief calls for secretary authentication and AI-assisted classification/priority with human review. The backend can use Gemini when `GEMINI_API_KEY` is configured; it sends only title, description, and location, never email. The queue pre-fills suggestions, keeps them separate from reviewed fields, and requires type, priority, and `humanReviewConfirmed: true` in every update. Without a key, on provider failure, or on an invalid response, the report is saved without a suggestion for manual classification. Tracking codes are unique per report and shown on submission, so tracking does not depend on email delivery. Staff access uses environment-configured HTTP Basic authentication. Do not use real or sensitive data with this temporary staff login.

## Local configuration

Copy `backend/.env.example` to `backend/.env` and set values locally:

- `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME`, and `SUPABASE_DB_PASSWORD`: PostgreSQL connection.
- `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`: Base64 encoding of exactly 32 random bytes; preserve it to decrypt existing records.
- `GEMINI_API_KEY`: optional; configure it as a local or hosting-provider secret. `GEMINI_MODEL` is optional and defaults to `gemini-3.5-flash-lite`.
- `OUVIDORIA_ADMIN_USER` and `OUVIDORIA_ADMIN_PASSWORD`: staff HTTP Basic credentials.
- `FRONTEND_ORIGINS`: exact CORS-allowed origins.

Never commit `.env`, credentials, or the encryption key. The stable `FOLLOW_UP_EMAIL_ENCRYPTION_KEY` is also used to derive report-specific access codes; changing it invalidates existing codes and prevents decrypting existing email. Hibernate uses `ddl-auto=validate`; it does not change the schema. Tests use isolated H2 and do not access Supabase.

## Data boundaries

- `chamados`: report data, status, reviewed classification/priority, and staff response.
- `acompanhamento_privado`: encrypted email associated with a report. It must not be returned by public or staff APIs.
- Photos: upload is not implemented; do not save files to disk as a substitute.
- Schema changes must be approved by the database owner and delivered as reviewed migrations.

## Implemented API

### Public report submission

`POST /api/chamados`

Request:

```json
{
  "title": "Projector is broken",
  "description": "The projector does not turn on.",
  "location": "Building B, room 12",
  "email": "person@example.com"
}
```

Returns `201 Created` with `protocol`, `accessCode`, `status`, and `createdAt`; it never returns the email. The access code is shown only in this response, and the submitter must save it. The report and private email are persisted in the same transaction.

### Report tracking

`POST /api/chamados/consulta`

Request:

```json
{
  "protocol": "protocol-returned-on-submission",
  "accessCode": "individual-code-returned-on-submission"
}
```

The backend derives a distinct HMAC-SHA256 code from the report protocol using a key derived from the stable encryption key. The code is not stored in the database or sent by email; it is returned only when the report is created. If the submitter loses it, this demo has no recovery flow. The response contains `protocol`, `status`, `createdAt`, `updatedAt`, and `teamResponse`, without email. An incorrect code or unknown protocol returns `404`.

### Staff queue — temporary authentication

Routes use HTTP Basic with `OUVIDORIA_ADMIN_USER` and `OUVIDORIA_ADMIN_PASSWORD`. Spring verifies the configured password with BCrypt. This is not Supabase Auth; the demonstration uses one shared account.

- `GET /api/admin/chamados?status=RECEBIDO&type=...&priority=...` — lists reports with optional filters.
- `PATCH /api/admin/chamados/{id}` — updates `status`, `type`, `priority`, `humanReviewConfirmed`, and `teamResponse`; type and priority are required, and `humanReviewConfirmed` must be `true`.

The queue response includes `suggestedType`/`suggestedPriority` and `reviewedType`/`reviewedPriority`. These routes require authentication and responses omit email. The frontend keeps the Basic credential in `sessionStorage` during the demonstration. Use HTTPS for any hosting, test data only, and strong credentials; this is not a production authentication/authorization design.

## Tests and execution

From `backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

MockMvc tests cover submission, private persistence, tracking, authentication, filters, updates, and CORS using H2. Normal application execution requires valid Supabase configuration/connectivity.

## Remaining production requirements

1. Approve the schema and migrations with the Supabase owner.
2. Decide whether production needs code expiry, rate limits, and an email-based recovery/delivery flow; the current code is shown once and cannot be recovered.
3. Define staff authentication/authorization (for example, an approved Supabase Auth integration), secure sessions, and audit trail.
4. Define encryption-key storage/rotation and retention policy.
5. Integrate Supabase Storage and validate permissions/limits before photo uploads.
6. Deploy frontend and backend over HTTPS, configure provider secrets, and restrict CORS to final origins.

Do not claim the full MVP is complete while these brief requirements remain outstanding.
