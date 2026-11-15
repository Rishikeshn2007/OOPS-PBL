# Campusly manual demonstration
Use a fresh demo database, not real student data. Record the observed results rather than assuming success.

1. Build and configure the application using AUTH_SETUP.md. Sign into /#/admin/login using the configured Gmail and Campusly admin password. Confirm all module links and dashboard counts. First demonstrate the user registration/resource approval flow from AUTH_SETUP.md in a separate browser profile.
2. Add a student, search USN/name/email, edit year, filter department, then delete it. Submit an invalid year and duplicate USN; errors must not close the form or create duplicates.
3. Add a faculty member and course; select the new instructor. Rename the faculty and confirm the course displays the new name. Try deleting assigned faculty: expect conflict. Delete the course, then faculty.
4. Add Classroom, Lab and Equipment resources; choose capacities and statuses. Equipment capacity is a unit count.
5. Add, search, edit and delete an activity. Creating it does not reserve its venue.
6. For tomorrow reserve a resource 09–11. Attempt 10–12 for the same resource/date: expect conflict. Reserve 11–12: expect success. A different resource at 10–12 is permitted.
7. Try a resource marked Maintenance, an end before start, and a past date. Expect rejection. Click a booked calendar block and cancel; the slot becomes available.
8. Open two browser tabs. Use the same available slot in both. Submit both; one succeeds and the other gets a conflict. Refresh both to see the shared database state.
9. Add a record, reload the page and sign in again if needed. Stop/restart the server and confirm the record remains. Delete the test record afterwards. Confirm that approval decisions and request histories survive restart too.
10. Open account menu -> Export database records. Open the JSON and verify all six collections are present.
11. Run the CLI profile documented in README. List resources and inspect Laboratory/Equipment-specific summaries. Add an Equipment resource with the example JSON, then delete it by ID.
12. Automated verification from the project root: `python scripts/manual_test.py`. It requires Python 3 and a running server; it creates temporary uniquely named records and cleans them up. `cd backend` then `mvn test` runs isolated in-memory integration tests.

To capture a persistence proof, note a unique record ID before restart and find that same ID afterwards. Screenshots alone do not demonstrate persistence or thread safety.
