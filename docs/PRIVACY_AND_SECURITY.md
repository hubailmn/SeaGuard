# Privacy and security
SeaGuard is a classroom prototype with fictional data only.

Authentication: Spring Security form login, BCrypt with salts, HttpOnly SameSite=Lax session cookies, session logout and normalized lowercase email. Public registration excludes OFFICER and enforces the password complexity requirement. Credentials for the fictional seed users are published only for the classroom workflow. No real secrets are committed.

| Operation | Owner | Linked passenger | Officer |
|---|---|---|---|
| Boat CRUD | Own only | No | Review context only |
| Permit request/edit | Own pending | No | No |
| Manifest safety detail | Own trips | Own assignment only | Review access |
| Confirm/decline | No | Own pending assignment | No |
| Approve/reject | No | No | Yes |
| Activate/complete | Own trip, valid state | No | Yes |
| Simulated GPS read | Own | Assigned | Yes |
| GPS write | Own active/overdue | No | Yes |
| SOS | Own active/overdue | Confirmed assignment | No |
| Alerts manage | No | No | Yes |
| Notifications | Own | Own | Own |

Role-specific routes protected by Spring Security and service-layer authorization checks use the authenticated user's database ID. Unauthorized access returns 403 or, for another user's object, a safe 404. REST exposes DTOs only; password hashes never appear in REST responses. National IDs and emergency contact information are not shown on general dashboards, only authorized safety details. Thymeleaf escapes user text; fetch mutations use CSRF token headers. Server validation supplements HTML form constraints.

The MySQL connection is configured through DB_URL, DB_USERNAME and DB_PASSWORD. No real production connection was verified. A production deployment needs HTTPS/secure cookies, private credentials, access audit, retention/deletion policy, penetration testing, rate limiting, incident-response procedures and explicit authorization from government authorities. GPS and SOS are only simulated. No external notifications or emergency services are contacted.
