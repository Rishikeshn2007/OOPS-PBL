# Google sign-in and approval setup

The source now uses React + Java 17 Spring Boot + SQLite. Firebase supplies Google identity only; Java owns account approvals, roles, requests and bookings. No Firestore database is required.

**The existing root campusly.jar is the old demonstration build. Rebuild it before running this feature.** No real credentials have been added.

## 1. Firebase Console

1. Create/select a project at https://console.firebase.google.com/.
2. Project settings > General > Your apps > add a Web app.
3. Authentication > Sign-in method > Google: enable the provider, choose a support email and save.
4. Authentication > Settings > Authorized domains: add localhost and 127.0.0.1 for whichever local URL you use. Add your actual hostname before deployment. New Firebase projects may require adding localhost explicitly.
5. If the associated Google OAuth consent screen is in testing, add the Google accounts you will demonstrate with as test users in Google Cloud Console.
6. Copy the web application's Firebase configuration into frontend/.env.local (copy frontend/.env.example first).

| Firebase config field | frontend/.env.local |
| --- | --- |
| apiKey | VITE_FIREBASE_API_KEY |
| authDomain | VITE_FIREBASE_AUTH_DOMAIN |
| projectId | VITE_FIREBASE_PROJECT_ID |
| appId | VITE_FIREBASE_APP_ID |

All four values must come from the same Firebase project. These web configuration values are intentionally public. Do not place an Admin SDK private key or a Google OAuth client secret in any VITE_ variable. This Firebase popup flow does not require manually placing an OAuth client ID/client secret in the application. Firebase manages the provider configuration.

The browser loads the Firebase Authentication SDK from Google's official gstatic CDN. Internet access is required when signing in. Restart Vite after editing .env.local; rebuild React for packaged use.

## 2. Java server credentials

Project settings > Service accounts > Firebase Admin SDK > Generate new private key. Save the downloaded JSON outside the source tree, for example C:/private/campusly-service-account.json.

Fill the **.env file in the project root** (next to start.cmd). Java loads it automatically both when launched from the root and when Maven runs from backend/. No PowerShell environment commands are required. The .env file is excluded from Git; .env.example provides a reusable template.

| .env setting | Value |
| --- | --- |
| FIREBASE_PROJECT_ID | Same projectId as the frontend |
| GOOGLE_APPLICATION_CREDENTIALS | Absolute filesystem path to the downloaded service-account JSON |
| CAMPUSLY_ADMIN_EMAIL | Exact administrator Gmail you choose |
| CAMPUSLY_ADMIN_PASSWORD | Your chosen separate Campusly password, at least 12 characters and at most 72 UTF-8 bytes |
| CAMPUSLY_ADMIN_PASSWORD_HASH | Optional alternative: an existing BCrypt hash; leave blank when using the plain password above |
| CAMPUSLY_COOKIE_SECURE | false on local HTTP; true when served over HTTPS |
| CAMPUSLY_DB | Optional SQLite path; omitted uses campusly.db in the launch directory |

Example .env (replace placeholders):
```dotenv
FIREBASE_PROJECT_ID=your-project-id
GOOGLE_APPLICATION_CREDENTIALS=C:/private/campusly-service-account.json
CAMPUSLY_ADMIN_EMAIL=your-admin@gmail.com
CAMPUSLY_ADMIN_PASSWORD='your-chosen-campusly-password'
CAMPUSLY_ADMIN_PASSWORD_HASH=
CAMPUSLY_COOKIE_SECURE=false
```

Use forward slashes for the Windows JSON path, as shown. Optional matching single or double quotes are supported; quote values to preserve leading/trailing spaces. Put comments on separate lines. Dollar signs, backslashes and equals signs are preserved. Restart Java after editing the file. Java hashes the plain admin password in memory at startup. If both password settings are filled, the BCrypt hash takes precedence. Existing operating-system environment variables and command-line configuration override .env values. Keep the .env and downloaded JSON private.

## 3. Build and run

Install JDK 17+, Node.js and npm. On Windows the build automatically downloads Maven into .tools and verifies Apache's SHA-512 checksum; no manual Maven installation or PATH change is required. The first build needs internet access. From the project root:
```powershell
.\build.cmd
```

Wait for BUILD SUCCESS. If the build fails, its window stays open and build.log contains the error. Stop any previously running Campusly terminal using Ctrl+C, then run start.cmd. Startup checks that the JAR contains the new authentication backend, .env loader and Google login frontend, so a failed build cannot silently launch the old demonstration.

For direct Maven commands on Windows, use the project wrapper: .\mvnw.cmd -f backend/pom.xml verify. Linux/macOS build.sh still needs Maven installed.

The admin login password is the **Campusly password you chose in .env**, not your Gmail/Google password. There is no default admin password. The configured email is allowlisted by Java; this separate admin login is local password authentication and does not sign into Google. Generating a hash manually is optional; the existing --hash-admin-password helper remains available for people who prefer storing a hash.

After filling .env and rebuilding:
```powershell
java -Duser.timezone=Asia/Kolkata -jar campusly.jar
```

User login: http://127.0.0.1:8080/#/login
Admin login: http://127.0.0.1:8080/#/admin/login
Admin dashboard after login: http://127.0.0.1:8080/#/admin

For development, fill the root .env, then run mvn spring-boot:run in backend/. In a second terminal run npm ci then npm run dev in frontend/. Open http://127.0.0.1:5173. Vite proxies API traffic to Java, keeping session cookies same-origin. Frontend Firebase values remain in frontend/.env.local; backend secrets are never included in the React build.

## 4. Demonstrate the flow

1. Sign in with a Google account. Java verifies the Firebase ID token, verified email and Google provider and creates a PENDING user.
2. The user sees only their approval page. Direct API calls also deny campus access.
3. In a separate browser/profile, log into the admin dashboard using the configured Gmail and Campusly admin password.
4. Approve the registration. The user selects Check approval status (also checked every 30 seconds).
5. The approved user browses Resources and opens My requests to submit a room/lab/equipment booking proposal.
6. My requests shows PENDING, APPROVED or REJECTED, with the admin note and review time.
7. The admin approves/rejects the request in the dashboard. Approval creates a booking atomically. Rejection creates no booking.
8. Two pending requests may ask for the same time. On approval Java rechecks date, maintenance and overlaps; an invalid approval fails and the request stays pending. The admin can reject it with an explanation.
9. Rejecting an already approved account revokes further API access. Signing in again preserves the decision. It does not reset the account to pending.

Resources/Bookings pages let the administrator manage inventory, maintenance and confirmed reservations. The other original campus management pages are administrator-only. Users cannot directly create or edit bookings or campus records, review registrations or fetch other users' request history. Approved users can submit requests; pending/rejected users cannot.

Account decisions may be changed by the admin. Resource-request decisions are final, with duplicate reviews rejected. An approved request is a historical decision: later cancellation of its confirmed booking does not change the historical request status. Existing legacy bookings remain confirmed and do not invent an owner. Existing resource requests prevent deleting their referenced resource; use Maintenance to retire it while retaining request history.

## 5. Implementation and security boundaries

Java checks access on every /api request, including exports and generic CRUD routes. Admin sessions use HttpOnly, SameSite=Strict cookies, expire after 30 minutes of inactivity and are replaced at login. Admin logins are limited to five failed attempts per remote address per 15 minutes per running server. All mutating API requests require X-Campusly-Request: true; CORS is not enabled. React sends the header automatically. Use HTTPS and CAMPUSLY_COOKIE_SECURE=true for hosted use. The server still binds to loopback by default; hosting Java requires your own server/reverse-proxy setup.

Admin sessions are in memory and disappear on server restart. Accounts, decisions and requests survive restart in SQLite. The local CLI is a trusted operator tool with filesystem access and still calls the Java services directly.

## 6. Tests

Run mvn verify in backend/ after installing Maven and allowing dependency downloads. ApprovalSecurityTest covers denied anonymous/invalid/pending/rejected access, ownership, role bypass, direct booking bypass, duplicate approval, approval conflicts, revocation and missing write headers. CampusIntegrationTest retains the original CRUD and reservation checks with an explicit authenticated admin fixture.

The scripts/ApprovalSmokeTest.java executable checks the actual domain/service/repository classes against an isolated SQLite database without touching campusly.db. See docs/TEST_RESULTS.md for what could be run in this environment.

Official references:
- Google sign-in: https://firebase.google.com/docs/auth/web/google-signin
- Verify Firebase ID tokens: https://firebase.google.com/docs/auth/admin/verify-id-tokens
- Service account setup: https://firebase.google.com/docs/admin/setup
- Browser CDN setup: https://firebase.google.com/docs/web/alt-setup

