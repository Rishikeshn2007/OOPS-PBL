# Verification of the authentication extension

Checked in the Windows workspace on 15 November 2026.

## Passed

- React production build: 58 modules transformed successfully. Used Vite's programmatic build API with configFile: false because the sandbox prevented esbuild from resolving the normal vite.config.js through its parent directories. The project uses the same default production settings; the existing config adds the React development plugin and development proxy.
- SQLite schema checks: node scripts/check-schema.mjs passed. A second initialization preserves accounts; invalid account statuses are rejected; request owners and referenced resources remain protected by foreign keys.
- Built React output copied into backend/src/main/resources/static for future source builds.

## Added but not executed here

- ApprovalSecurityTest: HTTP access control, pending/rejected registrations, invalid identities, request ownership, user attempts to call admin routes/direct booking APIs, admin password/session/logout, missing write headers, approval conflicts and duplicate decisions.
- Updated CampusIntegrationTest: existing CRUD and booking tests now use an explicit admin session fixture.
- scripts/ApprovalSmokeTest.java: actual domain/repository/service checks, including forced review-write failure and reservation rollback. It uses an isolated in-memory SQLite database.
- scripts/manual_test.py: updated to authenticate using environment-provided test admin credentials.

## Verification limits

Maven is not installed/on PATH, and network package downloads were denied. The new firebase-admin and spring-security-crypto dependencies could not be downloaded. A fallback javac check with libraries from the original JAR encountered filesystem access errors and unresolved classpath packages; it did not validate the Java implementation. No passing backend test run is claimed.

Real Google OAuth requires the user's Firebase project configuration and private server credentials. Browser sign-in, the admin dashboard in a browser, new Java server startup, packaged authentication behavior and persistence across new-server restarts were not verified.

The existing root campusly.jar is still the previous demonstration artifact. Run build.cmd or sh build.sh with Maven and dependency access, then follow AUTH_SETUP.md and run mvn verify before using the new backend. The old delivery's seven passing integration tests do not establish correctness of this extension. The older Word report also describes the original version.


## Root .env configuration update

- Added DotEnvLoader and checked it with the actual JDK: 11 standalone checks passed (missing file, UTF-8 BOM, quoted/unquoted values, literal Windows paths/password characters, blank values, repeated keys, root/backend lookup, local override and safe syntax errors).
- Java main now passes the .env values to Spring as default properties. Firebase loads the configured service-account JSON path through Spring configuration rather than requiring a shell environment variable.
- AuthenticationService accepts CAMPUSLY_ADMIN_PASSWORD and hashes it at startup when no explicit BCrypt hash is configured.
- Full Spring/Firebase integration and password authentication remain unverified here because Maven and the required dependencies are unavailable. Rebuild the JAR before using the new .env support.

## Windows build troubleshooting update

- Confirmed the root campusly.jar remains the original 12:43 artifact and lacks AuthController and DotEnvLoader.
- The user's build.log confirms the build stopped because Maven was not on PATH.
- build.cmd now uses mvnw.cmd, which downloads Apache Maven 3.9.16 into .tools and checks the pinned official SHA-512 checksum. It preserves failures in build.log and keeps its window open on failure.
- start.cmd now refuses JARs missing the new backend classes or Google login bundle. Verified that the actual legacy campusly.jar is rejected.
- Both PowerShell build helpers passed syntax parsing. Project-local Maven download was attempted here but this tool environment could not connect to the remote server, so the updated full build must be run from the user's terminal with internet access. The current JAR has not been replaced.
