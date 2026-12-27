# ANVESH – Java School / Platform Admin backend

This project contains only the Java Spring Boot backend. The .NET Student module and frontend are not included in this package.

## Responsibilities implemented here
- School registration with an initial `PENDING_APPROVAL` status.
- School Admin email verification and Platform Admin approval/rejection of school registrations.
- School Admin status lookup and approved-school directory responses (the public directory does not expose join codes).
- Teacher invitation, password setup, email verification, resend/cancel invitation, profile and password change.
- School join-code generation and USER school-join request submission/status/review.
- Notifications: list, unread list/count, mark one read, mark all read; join and school-review events create notifications.
- Platform Admin opportunity create/update/publish/close/delete and admin listing.
- Published opportunity discovery/search/category and optional PDF upload/view/download/delete.
- JWT role authorization for Platform Admin, School Admin, Teacher and USER routes.

## Important API routes
- `POST /api/schools/register`
- `GET /api/schools` and `GET /api/schools/{id}`
- `GET /api/schools/me/status`
- `GET /api/platform-admin/schools/pending`
- `PATCH /api/platform-admin/schools/{schoolId}/approve`
- `PATCH /api/platform-admin/schools/{schoolId}/reject`
- `POST /api/teachers`, `GET /api/teachers`, `PATCH /api/teachers/{id}/deactivate`
- `GET /api/school-admin/student-join-requests/school-code`
- `GET /api/school-admin/student-join-requests`
- `PATCH /api/school-admin/student-join-requests/{requestId}/review`
- `POST /api/student/school-join-requests` and `GET /api/student/school-join-requests/me`
- `GET /api/notifications`, `/unread`, `/unread/count`, `PATCH /{id}/read`, `PATCH /read-all`
- `/api/opportunities/**`

## Database preparation
The Java module expects the shared MySQL `users` and `schools` tables. `database/student_join_requests.sql` creates the Java-owned join-request table. `database/school_registration_status.sql` backfills existing schools to `APPROVED`; run it only if existing rows have a null status.

Database connection is intentionally not performed in this handoff. Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ANVESH_JWT_SECRET_BASE64`, `EMAIL_ENCRYPTION_KEY`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`, `PLATFORM_ADMIN_SETUP_SECRET`, and `FRONTEND_BASE_URL` in your local environment. Do not commit credentials.

## Notes
- Existing schools with a null `status` are treated as approved for backward compatibility. New registrations are pending until Platform Admin approval.
- The school directory does not return school join codes. A School Admin retrieves only their own code through the protected school-admin route.
- Testing/build verification and live database connection are intentionally not included in this handoff.
