# ProtectYou Insurance: Claims Workbench

One place for claims adjusters to manage their caseload, review claims, update status, attach documents and message
partner repairers.

- `api`: Spring Boot REST API
- `ui`: React front end
- `db`: PostgreSQL tables and sample data
- [docs/AI_JOURNAL.md](docs/AI_JOURNAL.md): how AI was used

## Run locally

You need Java 17+, Maven 3.6.3+, Node.js 22.22+ and PostgreSQL.

1. **Database and API:** follow [api/README.md](api/README.md). The API runs on http://localhost:8080.
2. **UI:** follow [ui/README.md](ui/README.md), then open the address shown in the terminal.
3. **Sign in** as `mei.tan@example.com`, password: _TODO_. Other adjusters: `arun.sharma`, `siti.rahman`,
   `nok.srisai` and `grace.lim`, all `@example.com` with the same password.

**Worth trying:** open the same claim in two browser tabs, change its status in one, then in the other. The second change
is refused, because it is based on old data.

## What it does

| Adjuster need | Status |
|---|---|
| Manage caseload | Worklist with search, filters, sorting and paging, most urgent first. Open, overdue and outstanding totals |
| Review a claim | Incident, financials, policy, claimant and timeline |
| Update status | Only allowed steps are offered. Every change is kept in the timeline |
| Attach documents | Details are saved and listed. **The file itself is not stored yet** |
| Message repairers | Sent in the background, with delivery status and resend |

## Key design decisions

| Decision | Why | Alternative considered |
|---|---|---|
| **React + TypeScript** | Adjusters stay in one screen all day, filtering and updating. Types catch mismatches with the API early | Angular: more structure than a few screens need |
| **PostgreSQL** | Claims, policies and history are strongly related, and a change must save completely or not at all. Totals are simple SQL | MongoDB: flexible documents, but this data is relational |
| **Spring Boot + JPA** | `@Version` detects conflicting edits, and audit columns fill themselves | JDBC: more control, more code |
| **One backend service** | One team and one database. Splitting it would add network failures without a benefit | Separate messaging service, if volume grows |
| **Session login** | "My claims" and the audit history need a trusted user | A user dropdown: anyone could act as someone else |
| **Filters in the page address** | A view survives a refresh and can be bookmarked | A global state library: not needed yet |

### API contract

JSON over REST under `/api/v1`. The API returns DTOs, never database entities.

| Endpoint | Purpose |
|---|---|
| `POST /claims/search` | Worklist: filters in the body, `page`, `size` and `sort` in the URL |
| `GET /workload/summary` | Open and overdue counts, outstanding total per currency |
| `GET /claims/{id}`, `GET /claims/{id}/events` | Claim details and timeline |
| `POST /claims/{id}/transitions`, `PUT /claims/{id}/reserve` | Change status or reserve. Both need the claim's `version` |
| `GET`, `POST /claims/{id}/notes` | Notes |
| `GET`, `POST /claims/{id}/documents`, `GET /claims/{id}/documents/{documentId}` | Documents. Download returns 501 for now |
| `GET /claims/{id}/repairers` | Repairers for the claim's type and market |
| `GET`, `POST /claims/{id}/messages`, `POST /claims/{id}/messages/{messageId}/retry` | Repairer messages |

### Handling failure

- **Partial writes:** a change and its history entry are saved in one transaction.
- **Stale data:** an update based on an old version gets `409 Conflict`, and the user is asked to reload.
- **Slow or failing repairer system:** messages are saved first and sent in the background, with up to 3 attempts. Pending
  messages survive a restart.
- **Failed requests:** each part of a page loads separately and has its own Retry button.

### Outstanding liability

Outstanding is reserve minus paid. It is calculated, never stored, so it cannot go out of date. Only open claims count, and
currencies are never added together because there are no exchange rates.

## Security

**In place**

- Every claims API needs a login. The session is kept on the server, and deactivated users cannot log in.
- A failed login gives the same message for an unknown email and a wrong password.
- Every change records who made it and when, taken from the session and never from the request.
- Input is validated on the server. Uploads are limited to PDF, JPEG and PNG, up to 10 MB.
- Database queries use parameters, which prevents SQL injection. React escapes displayed text, which prevents script
  injection.
- Unexpected errors return a general message, without internal details.

**Before production**

- Replace SHA-512 with BCrypt or company single sign-on, and limit repeated login attempts.
- Turn on CSRF protection, use HTTPS and secure cookies, and move the database password to a secret store.
- Add rules for who can view and change a claim. Today any adjuster can.
- Scan uploaded files for viruses and check their real content.
- Run these scans on every pull request, fix what they find, and block the merge on high or critical issues:

| Scan | Finds | Status |
|---|---|---|
| SCA (dependencies) | Libraries with known vulnerabilities | `npm audit` on the UI: 0 found on 25 Dec 2026. API not scanned yet |
| SAST (source code) | Unsafe code and secrets in the repository | Not run yet |
| DAST (running app) | Problems visible from outside, such as missing headers | Not run yet |
| AI code review | Logic and access mistakes that fixed rules miss | Not run yet. A person confirms each finding |

## Assumptions

- The six markets are Singapore, Malaysia, Thailand, Hong Kong, Indonesia and Australia.
- Adjusters are the only users, and any adjuster can open and update any claim.
- New → Under review → Awaiting info, Approved or Rejected. Awaiting info returns to Under review. Approved → Settled →
  Closed. Rejected → Closed, or Under review after an appeal.

## Known gaps

- **Documents:** files are not stored, so they cannot be downloaded.
- **Reserve and notes:** the API is ready, but there is no screen.
- **Not built:** assigning claims and recording payments.
- **Repairers:** the repairer system is simulated, and repairers cannot reply.
- **Security:** passwords use unsalted SHA-512, CSRF protection is off, and the database password is in `application.yml`.
  This is acceptable only for a local demo. See [Security](#security).
- **Slow responses:** the UI shows loading states but has no request timeout.
- **Tests:** the API's controllers and services are tested. The UI has no automated tests.

## What I would do next

1. Store documents in S3, and check file contents on the server.
2. Use BCrypt or company single sign-on, turn on CSRF protection, move secrets out of the code and add the security scans.
3. Add the reserve and notes screens, then claim assignment.
4. Add UI tests for the status change and conflict flow, and a request timeout.
