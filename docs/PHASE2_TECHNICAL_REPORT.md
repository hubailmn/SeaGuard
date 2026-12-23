# SeaGuard — Phase 2 Technical Report

Marine Trip Permit & Safety Monitoring System  
Umm Al-Qura University | CS3809 — Software Implementation Systems  
23 December 2026 | Academic prototype

| Team member | Student ID |
|---|---|
| Assel Basardah | 446016750 |
| Ammar Hani Fatta | 445002810 |
| Faisal Elwan | 446002852 |
| Meshal Munshi Ahmed | 446003392 |
| Mohammad Nedhal Al Hubail | 446013271 |

## 1. Overview and problem statement

Recreational marine trip records, passenger manifests and safety updates can become fragmented when separate manual processes are used. SeaGuard brings them together in a web application that gives owners a permit request workflow, passengers access to their assigned trips, and authorized officers a review and monitoring dashboard. The objective is to demonstrate a coherent software implementation, not to provide a real emergency-response or government permit service.

## 2. Implemented scope

| Feature | Implemented behavior |
|---|---|
| F1 Authentication | Owner/passenger registration, BCrypt login, authorized officer demo account, role dashboard, logout |
| F2 Boats and permits | Owner-specific boat management, capacity, pending permit creation/edit, schedule validation |
| F3 Passenger manifest | Add/remove while pending, identity and emergency-contact fields, duplicate and capacity checks |
| F4 Officer dashboard | Pending review, approval/rejection with reason, active/overdue monitoring, lifecycle transitions |
| F5 Safety monitoring | GPS simulation, SOS, periodic overdue detection, alert acknowledgment and resolution |
| F6 Passenger portal | Assigned trips, confirm/decline, in-app notifications, confirmed-passenger SOS |

The default database is H2 in MySQL compatibility mode. All seed records are fictitious. MySQL schema and profile are included but not validated against a live MySQL instance. The system does not integrate with real GPS devices or dispatch services.

## 3. Three-tier architecture

The presentation tier renders role-specific Thymeleaf pages and uses Bootstrap for responsive styling. JavaScript fetch calls update the simulated coordinates and alerts without reloading the page. The application tier uses Spring MVC controllers, authentication filters, DTO validation and transactional services. The data tier consists of Spring Data JPA repositories, Hibernate and a relational database. Separation keeps business rules independent of browser requests and allows the same service validation to apply across HTML and REST entry points.

```mermaid
flowchart TB
  U[Owner / Passenger / Officer browser] --> P[Presentation: Thymeleaf, Bootstrap, JavaScript, Leaflet]
  P --> C[Spring MVC and REST controllers]
  C --> S[Spring Security and DTO validation]
  C --> B[Transactional domain services]
  S --> B
  J[Scheduled overdue monitor] --> B
  B --> R[Spring Data JPA repositories]
  R --> D[(H2 demo / MySQL profile)]
```

Controllers translate HTTP requests into service calls. Services enforce ownership, transitions, capacity and validation; repositories isolate persistence and use locks for critical updates. The scheduler checks overdue active trips and creates an alert if needed. No browser input directly controls SQL.

## 4. Relational design

```mermaid
erDiagram
  USERS ||--o{ BOATS : owns
  USERS o|--o{ TRIP_PERMITS : reviews
  BOATS ||--o{ TRIP_PERMITS : has
  TRIP_PERMITS ||--o{ TRIP_PASSENGERS : contains
  USERS o|--o{ TRIP_PASSENGERS : links
  TRIP_PERMITS ||--o{ ALERTS : raises
  USERS o|--o{ ALERTS : acknowledges
  USERS o|--o{ ALERTS : resolves
  USERS ||--o{ NOTIFICATIONS : receives
  TRIP_PERMITS ||--o{ NOTIFICATIONS : describes
```

| Table | Primary key and associations | Main fields |
|---|---|---|
| users | user_id | name, email, phone, national ID, password hash, role, created_at |
| boats | boat_id; owner_id to users | name, registration, capacity, type, status |
| trip_permits | trip_id; boat_id and optional reviewed_by | type, port, schedule, actual return, status, reason, GPS |
| trip_passengers | manifest_id; trip_id and optional passenger_id | name, national ID, phone, emergency contact, confirmation |
| alerts | alert_id; trip_id; optional acknowledging/resolving officers | type, status, timestamps, notes |
| notifications | notification_id; user_id and trip_id | message, read status, created_at |

Foreign keys retain referential integrity. Unique email, national ID, boat registration and trip/national-ID pairs prevent duplicate records. CHECK constraints enforce positive capacity, defined states, valid dates and coordinates. Indexes support common queries by owner, passenger, return deadline, alert status and unread notifications. Manifest contact snapshots support unregistered passengers while registered passengers can be linked to their account.

## 5. Permit lifecycle

```mermaid
stateDiagram-v2
  [*] --> PENDING
  PENDING --> APPROVED : officer approval
  PENDING --> REJECTED : reason required
  APPROVED --> ACTIVE : activate
  ACTIVE --> COMPLETED : return
  ACTIVE --> OVERDUE : deadline exceeded
  OVERDUE --> COMPLETED : return
  REJECTED --> [*]
  COMPLETED --> [*]
```

An owner can change pending requests, but the manifest is locked following review. Activation and completion enforce the allowed transitions; completion records actual return time. SOS does not change permit status. The overdue monitor updates active trips, inserts an unresolved alert at most once per trip/type and sends notifications. Alert status itself moves from OPEN to ACKNOWLEDGED to RESOLVED; direct resolution from OPEN is also supported.

## 6. REST interfaces

All calls require an authenticated session. Mutating requests include the CSRF header supplied by the rendered page. Coordinates must be finite and in geographic range. JSON responses use DTOs and contain no account passwords or national IDs.

| Method and path | Authorization | Body | Success | Error example |
|---|---|---|---|---|
| GET /api/trips/{id}/gps | Owning owner, linked passenger, officer | None | 200: GPS DTO | 404 inaccessible trip |
| POST /api/trips/{id}/gps | Owning owner or officer; active/overdue | latitude, longitude | 200: updated GPS DTO | 400 invalid coordinates |
| POST /api/trips/{id}/sos | Owning owner or confirmed passenger; active/overdue | None | 201: alert DTO | 400 already unresolved; 403 forbidden |
| GET /api/alerts | Officer | None | 200: array of unresolved alert DTOs | 403 other role |
| PATCH /api/alerts/{id}/acknowledge | Officer | None | 200: ACKNOWLEDGED alert | 400 invalid state |
| PATCH /api/alerts/{id}/resolve | Officer | Optional notes | 200: RESOLVED alert | 400 already resolved |

GPS response fields: tripId, status, latitude, longitude, lastUpdate. Alert response fields: alertId, tripId, boat, type, status, triggeredAt, latitude, longitude, notes. Error responses contain timestamp, status, error, message and path. Unauthenticated requests receive 401; forbidden operations receive 403; an inaccessible object can return 404 without disclosing existence.

## 7. Security and privacy

Spring Security restricts routes by role; services additionally check the authenticated database account against ownership and passenger assignments. Public registration cannot create an officer. Password hashes use BCrypt; demo passwords are fictional and are intentionally supplied only for classroom use. CSRF protection applies to forms and fetch mutations. Bean Validation and service checks enforce data constraints. General dashboards omit sensitive identification and emergency-contact fields; restricted manifests expose safety information only where needed. Thymeleaf escapes user-entered text. Database credentials are provided through environment variables.

The application is a prototype. Production deployment would require government authorization, secure HTTPS, independently provisioned accounts, privacy review, consent and retention policies, audit trails, rate limiting and real authorized integrations. See PRIVACY_AND_SECURITY.md.

## 8. Agile implementation and Git

The Phase 1 proposal defined eight backlog items and four planned iterations. The local history records meaningful implementation milestones rather than invented dates or team activity.

| Backlog | GitHub issue | Commit |
|---|---|---|
| PB-01 Setup/authentication | #4 | a2a1410, 01ced8f |
| PB-02 Boat management | #1 | 7380c10 |
| PB-03 Trip requests | #5 | 7380c10 |
| PB-04 Manifest | #3 | 7090619 |
| PB-05 Officer workflows | #8 | f1a75d1 |
| PB-06 Monitoring | #7 | 0ecb2b4 |
| PB-07 Passenger portal | #6 | 0e3902e |
| PB-08 Testing and submission | #2 | c2c4e06 |

Repository: https://github.com/hubailmn/SeaGuard (private). Issues are accessible at the repository's /issues/{number} paths. Branches: setup/project-database, feature/f1-auth, feature/f2-boats-permits, feature/f3-manifest, feature/f4-officer-dashboard, feature/f5-monitoring-api, feature/f6-passenger-portal, test/minimal-suite and docs/phase2-submission. Local compile checks passed before each implementation merge. A GitHub Actions workflow is included. Remote pushes and PR/review evidence are pending; DNS prevented Git transport in the coding environment.

Iteration 1 (planned weeks 8–9): setup, database, authentication and boats. Iteration 2 (10–11): permits, manifest and review workflow. Iteration 3 (12–13): monitoring and passenger portal. Iteration 4 (14–15): automated testing, build and submission preparation. See AGILE_EVIDENCE.md for detailed links.

## 9. Testing and verification

| Executed test group | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| Domain unit tests | 2 | 0 | 0 | 0 |
| Spring integration tests | 6 | 0 | 0 | 0 |
| Total | 8 | 0 | 0 | 0 |

The final clean package completed at 08:48 Riyadh time on 23 December 2026. Environment: macOS, Java 21.0.7 targeting Java 17, Maven Wrapper 3.9.9, H2 MySQL compatibility mode. A temporary offline Maven cache was used because the coding environment could not reach Maven Central. Both clean test and clean package passed.

Unit tests check permit transitions and manifest capacity. Integration tests exercise actual H2 persistence, seeded login, all role dashboards, permit and manifest workflow, confirmation, notifications, GPS, SOS, overdue deduplication, acknowledgment and resolution, invalid data and unauthorized requests. The live user-started browser session also verified officer approval, trip activation, GPS coordinate display, alert acknowledgment and owner/passenger dashboards. Alert resolution was verified via the integration suite; the original browser prompt dialog was replaced with an inline notes field. A separate Selenium browser profile is provided, but has not yet completed in the coding environment due to network and local socket restrictions. See TEST_EVIDENCE.md.

## 10. Screenshots and live demonstration

The live application was opened at http://localhost:8080/login; verified workflows are recorded in the test evidence. The Selenium profile captures real PNG screenshots of login, owner dashboard, permit form, manifest, passenger dashboard, officer review, active trip, alert feed and forbidden access in docs/screenshots/. At the time of this report, the screenshot files have not yet been captured and verified. No screenshot is fabricated.

Suggested demonstration: show owner login, boat and permit request, manifest linking a registered passenger, passenger confirmation, officer approval, activation, simulated GPS, overdue/SOS alert, resolution and a forbidden-access example. See DEMO_SCRIPT.md.

## 11. Run and deployment

Prerequisites: JDK 17 or newer; Maven Wrapper; network access for initial dependencies. Run from the repository root:

```sh
./mvnw spring-boot:run
./mvnw clean test
./mvnw clean package
java -jar target/seaguard-1.0.0-SNAPSHOT.jar
./mvnw -Psystem-tests verify
```

Open http://localhost:8080. H2 demo data resets at restart. Demo accounts: owner@seaguard.local / Owner@123; passenger@seaguard.local / Passenger@123; officer@seaguard.local / Officer@123. For MySQL, create a fresh database, import src/main/resources/schema.sql and run with DB_URL, DB_USERNAME and DB_PASSWORD set and the mysql profile active. The MySQL profile requires a provisioned officer account and does not load demo data. Refer to README.md for detailed commands.

## 12. Planned and actual contributions

The proposal defines roles as Member 1–5. For the table, the listed cover-page order is used as a proposed mapping, which the group should confirm. Individual contribution evidence must be verified by each student rather than inferred from authorship under one local account.

| Member | Planned responsibility (proposal section 6.4) | Actual individual evidence |
|---|---|---|
| Assel Basardah | Project lead, security/Auth, PB-01 and PB-08 | Team confirmation and independent evidence pending |
| Ammar Hani Fatta | Boats and permits, PB-02 and PB-03 | Team confirmation and independent evidence pending |
| Faisal Elwan | Database and passenger modules, PB-04 and PB-07 | Team confirmation and independent evidence pending |
| Meshal Munshi Ahmed | Officer dashboard and UI, PB-05 and PB-08 | Team confirmation and independent evidence pending |
| Mohammad Nedhal Al Hubail | REST, monitoring and QA, PB-06 and PB-08 | Repository owner; individual code attribution not established |

## 13. Conclusion and acknowledgment

The six core features are implemented and the executable prototype has passed its local unit/integration tests. Final submission still requires screenshot evidence, independent reviews and contribution confirmation, remote Git publication, and the visual checks of exported deliverables. MySQL operational validation and production hardening remain outside the verified classroom scope.

References: CS3809 Final Project Description and Rubric; SeaGuard Phase 1 Proposal (sections 6.4–6.5 and backlog); repository source and Git history; local Maven Surefire results dated 23 December 2026. External libraries: Spring Boot, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, Bootstrap, H2, MySQL Connector/J, Leaflet/OpenStreetMap, JUnit, Mockito and Selenium. Maven Wrapper scripts originate from Apache Maven. OpenAI ChatGPT assisted implementation, testing and documentation. The team should review the resulting work and disclose its use in accordance with course requirements.
