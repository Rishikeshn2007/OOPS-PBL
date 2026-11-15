# Campusly

React frontend and Java 17 Spring Boot backend for the OOP campus management project.

The source now includes Firebase Google sign-in, administrator approval of registrations, resource booking requests with PENDING / APPROVED / REJECTED status, and a separate password-protected administrator dashboard.

**Start with [docs/AUTH_SETUP.md](docs/AUTH_SETUP.md).** It lists every credential, where to put it, Firebase Console steps, build commands and a complete demonstration flow. Fill the root .env for Java and frontend/.env.local for React. Templates are .env.example and frontend/.env.example.

**The included campusly.jar predates these changes. Run build.cmd (Windows) or sh build.sh before launching it.** On Windows, build.cmd downloads a verified project-local Maven automatically; no global Maven installation or PATH change is needed. The first build needs internet access. Java loads the root .env automatically and hashes the configured admin password at startup. Wait for BUILD SUCCESS before running start.cmd. Failed builds stay visible and save details in build.log; start.cmd refuses the old demonstration artifact.

## Run from source

Requires JDK 17+, Node.js 20.19+ (or 22.12+) and npm. Windows downloads Maven automatically; Linux/macOS build.sh requires Maven 3.9+.

1. Configure Firebase web values in frontend/.env.local.
2. Fill FIREBASE_PROJECT_ID, GOOGLE_APPLICATION_CREDENTIALS, CAMPUSLY_ADMIN_EMAIL and CAMPUSLY_ADMIN_PASSWORD in the root .env file.
3. Run build.cmd or sh build.sh from the root.
4. Choose a separate Campusly admin password of at least 12 characters; no password-hash command is required.
5. Run java -Duser.timezone=Asia/Kolkata -jar campusly.jar.
6. Open http://127.0.0.1:8080/#/login for users or http://127.0.0.1:8080/#/admin/login for administrators.

For development run mvn spring-boot:run in backend/ and npm ci followed by npm run dev in frontend/. Open http://127.0.0.1:5173. Keep a consistent hostname when using session cookies.

SQLite creates campusly.db in the launch directory, or use CAMPUSLY_DB to choose a path. The schema adds user_accounts and resource_requests without replacing existing campus records. Back up the database while Java is stopped. Demo campus records are seeded only once; sign-in is no longer a demonstration identity.

## Access and workflow

- Google users register as PENDING and see an approval screen until an admin approves them. Rejected accounts remain blocked.
- Approved users browse resources and submit resource booking proposals. My requests shows the decision, review time and admin note.
- Admins sign in using the configured Gmail and a separate Campusly password. They review accounts and requests, monitor reservations, manage resources and use the original campus CRUD pages.
- Pending requests do not reserve time. Approval revalidates availability and atomically creates a confirmed booking. Rejection creates none. Conflicting/expired/unavailable proposals stay pending when approval fails.
- Java enforces authorization on every API call. Account decisions and request ownership cannot be supplied by the browser.

The local CLI remains available to trusted machine operators: java -jar campusly.jar --spring.profiles.active=cli. It shares the domain/services/repositories and demonstrates polymorphic summary methods.

## Structure and OOP

The existing inheritance hierarchy, Bookable interface, generic CrudRepository, JDBC implementation and resource polymorphism are preserved. New authentication and approval code uses model, repository, service, controller and security packages, constructor injection, immutable records, an approval enum and an IdentityVerifier interface.

- [docs/OOP_GUIDE.md](docs/OOP_GUIDE.md): concepts and viva questions, including the new flow.
- [docs/CLASS_METHOD_INDEX.md](docs/CLASS_METHOD_INDEX.md): class/method inventory and extension.
- [docs/AUTH_SETUP.md](docs/AUTH_SETUP.md): configuration, flow, permissions and test instructions.
- [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md): current verification and limits.
- The older Word project report describes the original delivery; update it with this authentication extension before submission.

## API

Public login: POST /api/auth/admin/login. Current identity: GET /api/auth/me. Logout: POST /api/auth/logout. User authentication uses an Authorization: Bearer Firebase-ID-token header; admin authentication uses an HttpOnly session cookie. Every write also needs X-Campusly-Request: true.

Approved users: GET /api/state (resource catalog only), GET /api/resources, GET /api/resources/{id}, GET /api/requests (own history), POST /api/requests (resourceId, date, start, end, purpose).

Admins additionally: GET /api/admin/users, PUT /api/admin/users/{uid}, PUT /api/admin/requests/{id}. Reviews accept {"status":"APPROVED" or "REJECTED","note":"optional"}. Generic CRUD and /api/export are admin-only. Admin /api/state returns the original campus collections.

Booking constraints remain integer-hour slots 08:00–18:00, today or later, with exclusive end times. SQLite triggers protect against overlapping confirmed reservations. Maintenance blocks new bookings. Historical requests retain their resource references.

## Validation

Run mvn verify in backend/. For a live authenticated HTTP check, set CAMPUSLY_ADMIN_EMAIL and CAMPUSLY_TEST_ADMIN_PASSWORD, start a test instance and run python scripts/manual_test.py. The script creates and removes only its own records; use a separate test database.

## Ownership

The provided React interface and existing Java OOP project are preserved and extended. The original source supplied no license; no new ownership or license claim is made. Fill actual team names, USNs and contributions before submission.

