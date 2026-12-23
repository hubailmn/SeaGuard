# SeaGuard: Marine Trip Permit & Safety Monitoring System
CS3809 — Software Implementation Systems, Umm Al-Qura University

SeaGuard is a three-role academic prototype for marine trip permit requests, passenger manifests, Coast Guard review and simulated maritime safety monitoring. It does not issue official permits, collect real GPS data, or dispatch emergency services. Use fictional data only.

## Run locally
Requires JDK 17 or newer and internet access on the first Maven build. The wrapper pins Maven 3.9.9. The default H2 database is in memory and initializes from `schema.sql` and `data.sql` at each startup.

```sh
./mvnw spring-boot:run
```

Open http://localhost:8080. On Windows use `mvnw.cmd spring-boot:run`. Stop with Ctrl+C. Build a runnable JAR with `./mvnw clean package`, then run `java -jar target/seaguard-1.0.0-SNAPSHOT.jar`. Set `SERVER_PORT=8081` if 8080 is occupied.

| Role | Email | Demo password |
|---|---|---|
| Owner | owner@seaguard.local | Owner@123 |
| Passenger | passenger@seaguard.local | Passenger@123 |
| Officer | officer@seaguard.local | Officer@123 |

Public registration is limited to owner and passenger accounts. Demo accounts are intentionally public for this prototype; do not expose them on a public server.

## Features
- Spring Security session authentication, BCrypt and role/object authorization.
- Owner boat registration/edit/deactivation, pending permit creation/edit, manifest capacity and duplicate validation.
- Coast Guard review, approval/rejection reason, active/overdue dashboards, activation and completion.
- Simulated GPS REST API, SOS, scheduled overdue alerts, acknowledgment and resolution.
- Passenger trip list, confirm/decline and persistent in-app notifications.

## Architecture
Thymeleaf/Bootstrap and JavaScript fetch form the presentation tier. Spring MVC, Spring Security, transactional services and scheduler form the application tier. Spring Data JPA/Hibernate and H2/MySQL form the data tier. REST endpoints return DTOs, not entities. The executable schema contains six normalized tables.

## MySQL profile
Create a fresh MySQL 8 database and import the schema once. Do not import H2-specific demo seed data into production. The MySQL profile validates the existing schema and does not initialize demo users. A trusted administrator must provision the officer account with a BCrypt hash before operational use.

```sh
mysql -u <administrator> -p -e 'CREATE DATABASE seaguard;'
mysql -u <administrator> -p seaguard < src/main/resources/schema.sql
export DB_URL='jdbc:mysql://localhost:3306/seaguard?serverTimezone=Asia/Riyadh'
export DB_USERNAME='<database-user>'
export DB_PASSWORD='<database-password>'
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Use a narrowly privileged database user and keep secrets outside Git. The MySQL profile is configured but not verified against a running MySQL server in this environment.

## Tests
```sh
./mvnw clean test
./mvnw clean package
./mvnw -Psystem-tests verify
```

The system profile uses Selenium ChromeDriver and an isolated Spring Boot server on a random local port. Chrome/Chrome for Testing and a compatible driver must be available (Selenium Manager can obtain them when internet access is available). It generates real screenshots in `docs/screenshots/`. See `docs/TEST_EVIDENCE.md` for actual results.

## Deployment and troubleshooting
For the classroom, use localhost. For a real service, terminate HTTPS, provision unique accounts, set secure cookies, establish data retention and incident-response policies, and use authorized GPS and government integrations. If Maven cannot download dependencies, connect to Maven Central on the first build. If a port is occupied, set SERVER_PORT. If map tiles fail, the coordinate card still works; Leaflet/OpenStreetMap require network access. Default demo data resets after a JVM restart.

Repository: https://github.com/hubailmn/SeaGuard (private). See the Phase 2 report, Agile evidence, security review and demo script in `docs/`.

External dependencies: Spring Boot 3.3.5, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, Bootstrap 5.3.3, H2, MySQL Connector/J, Leaflet 1.9.4/OpenStreetMap, JUnit/Mockito and Selenium. AI-assisted implementation and documentation: OpenAI ChatGPT. Review and verify the code as a team; acknowledge assistance according to course rules.
