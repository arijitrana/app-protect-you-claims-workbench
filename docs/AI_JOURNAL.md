# AI Working Journal

**Tool:** Claude, Gemini

**How I used it:** I built the foundation myself—the database design, project setup, login, and exception handling—and implemented the complex business logic one small task at a time. Claude and Gemini handled the repetitive work, such as boilerplate classes, unit tests, and sample data, and I revised anything I didn't agree with.

## What I did myself

- **Database:** finalized the 10 tables, naming and audit columns, and generated the table SQL from my own Excel sheet.
- **Base projects:** set up the Spring Boot and React projects, structure and styling base.
- **Backend foundation:** Spring Security form login and its handlers, exception handling, and the user details API.
  Claude helped fix and extend these.
- **Direction:** login before claims, API before UI, MUI, and server-side paging and sorting.

Entries up to the claim page were compiled on 25 Dec from the Claude Code session history. Times are IST.

## Log

| When | What I asked for | Result |
|---|---|---|
| 24 Dec, 20:00 | Read the brief, compare technologies, suggest tables | React and a relational database; a first draft of 9 tables |
| 24 Dec, 23:30 | Table design, one table at a time | 10 tables, in my own format and naming |
| 25 Dec, 01:00 | JDBC or JPA, then entities and repositories | JPA, for `@Version` conflict checks and audit columns |
| 25 Dec, 01:40 | Fix form login; login page, header and redirects | Session login working end to end |
| 25 Dec, 03:00 | Sample data, worklist and summary APIs | 25 claims across six markets; filters, paging and totals |
| 25 Dec, 03:20 | Claims table and summary cards | Server-side paging and sorting |
| 25 Dec, 03:45 | Claim detail and events, API and UI | Claim page with Overview and Timeline tabs |
| 25 Dec, 04:27 | Remaining APIs | Status change, reserve, notes and repairer messages; document endpoints without storage |
| 25 Dec, 04:35 | Status change UI only | Dialog with the allowed next steps; warns when someone else changed the claim |
| 25 Dec, 04:58 | Attach documents UI | Documents tab with list, upload and download; tested with fake storage, as real storage is still a TODO |
| 25 Dec, 05:03 | Save and list document details instead of throwing an error | Details and history saved in the database; S3 upload and download still TODO |
| 25 Dec, 05:08 | Repairer messages UI | Send, delivery status and retry; refreshes while a message is being sent |
| 25 Dec, 05:13 | Help wording the reasons for my overrides | Drafted by Claude from the project; the SHA-512 reason is my own |
| 25 Dec, 05:17 | Main README | Drafted by Claude: setup, design decisions, assumptions, known gaps and next steps |
| 25 Dec, 05:20 | JUnit tests for the controllers | 43 tests with mocked services; checked that they fail when validation, login or status codes are broken |
| 25 Dec, 05:24 | JUnit tests for the services | 28 more tests for error paths, retries and undoing partial writes; checked that they fail when the services are broken |
| 25 Dec, 05:44 | Security handling points | In large enterprise applications, SCA, SVA, DVA, and AI scan findings must be reviewed and remediated to secure the application. |

## Technology choices

I have analyzed the options, then decided.

**Database: PostgreSQL**

| Alternative | Why not |
|---|---|
| MongoDB | Claims, policies, claimants and history are strongly related. Foreign keys, joins and totals are natural in SQL, and MongoDB's flexible documents are not needed here |
| MySQL | Would also work. I preferred PostgreSQL for its strict data checks and its room to grow, such as indexed JSON and partial indexes |
| Oracle, SQL Server | Also capable, but paid licences for production use add cost without a benefit for this app |

**Front end: React with TypeScript**

| Alternative | Why not |
|---|---|
| Angular | A full framework with more structure and setup than a few screens need |
| Vue | Would also work. React has the larger choice of libraries, and MUI gave me the table, forms and dialogs ready-made |

## Where I overrode the AI

| AI suggested | I chose | Why |
|---|---|---|
| H2 now, PostgreSQL later | PostgreSQL from the start | One database for development and production, so SQL, data types and constraints are proven on the real one. H2 is used only in tests. Cost: reviewers must install PostgreSQL |
| No login, just a "current adjuster" dropdown | Real login with Spring Security | "My claims" and the audit history need a trusted user. With a dropdown, anyone could act as another adjuster |
| Separate `adjuster` and `app_user` tables | One `app_user` table | Every user is an adjuster, so a second table would add a join and no information. The `role` column leaves room for other users |
| BCrypt password hashes | SHA-512 | The app is a local demo, so I kept password handling simple, without salting. Enterprise-level security is not required here. For real use I would switch to BCrypt |
| Six URL parameters for claim search | A request body (`POST /claims/search`) | Too many parameters on one method |
| Saving documents to a local folder | No storage code; a TODO for S3 or another storage service | A local folder does not work with more than one server and would be thrown away later. Details and history are saved now, and only the file transfer is left. Cost: files cannot be downloaded yet |
| Document endpoints that only return an error until storage exists | Save and list the document details now | The list, history and screen work today, and only the file transfer waits for S3 |
| Ready-made `CREATE TABLE` queries | SQL generated from my own Excel sheet | One set of formulas keeps every table in the same format |
| Different names per table, such as `uploaded_by`, `sent_by` and `created_at` | The same audit column names in every table | Easier to read, and JPA can fill them from shared base classes |
| Repositories for claimant, policy and policy holder | Deleted them | Nothing used them, because these details load with the claim |

## Where the AI was wrong

| Problem | How it was found | Fix |
|---|---|---|
| Its failed build left my app running with Spring's default Basic login | I asked why Basic login was on when I use form login | Rebuilt the project; it now builds in a separate copy |
| Search returned 400 when `mine` was missing | Calling the API over HTTP | A missing value now means "my claims" |
| Sorting by status could repeat or skip claims between pages | Claude, reviewing its own API while building the table | Added a tie-breaker and a test |
| README said the tests need no database | Running the build without one | Corrected the README |
| It suggested to keep the password column as 100 characters, but a SHA-512 hash needs 128 | Login could never succeed | Made the column longer |
| Two pending sample messages in my database became sent, possibly because of its test run | Claude noticed it afterwards | Later test runs had sending turned off or used a temporary database |

## What I learned

- **Pace:** AI was fastest on repetitive work such as entities, sample data and table screens.
- **Quality:** its code usually looked right. The mistakes appeared only when it was run, so each step was tested
  against a real database or in the browser.
