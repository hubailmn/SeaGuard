# Testing evidence
Environment: macOS, Java 21.0.7 targeting Java 17, Maven Wrapper 3.9.9, Spring Boot 3.3.5, H2 in MySQL compatibility mode. The test application disables the scheduler; time is controlled by passing explicit timestamps to overdue detection. A copied temporary Maven cache was needed because the coding environment cannot write to the normal Maven cache or reach Maven Central.

## Executed checks
- H2 scripts executed successfully using the H2 SQL shell: 3 users, seed boats, pending/approved/active/overdue permits, 1 open alert, notifications.
- All implementation branches passed Maven compile.
- Wrapper `clean test` and `clean package` executed with offline temporary cache: **8 tests, 0 failures, 0 errors, 0 skipped. BUILD SUCCESS.**
- Verified Spring context, six JPA repositories, schema validation and MockMvc rendering. The package produced the executable Spring Boot JAR.
- Real in-app browser walkthrough (user started local server): officer pending review approved; trip activated; GPS updated to 21.4225, 39.8262; dashboard reflected new coordinates; overdue alert acknowledged; owner and passenger signed in; passenger received approval and activation notifications. The browser's unsupported prompt dialog prevented resolving the alert during that walkthrough; inline resolution notes replaced it afterward. Service resolution passed automated testing.

| Test class/method | Evidence |
|---|---|
| DomainUnitTest.stateMachine | Valid transitions, terminal transition rejection |
| DomainUnitTest.capacityEnforcedBeforeInsert | Mockito rejects capacity overflow before save |
| SeaGuardIntegrationTest.seededCredentialsAndRolePages | BCrypt credentials, login and all three rendered role dashboards |
| SeaGuardIntegrationTest.permitManifestApprovalAndNotifications | Actual JPA persistence, passenger confirmation, review, reviewer, notifications, locked manifest |
| SeaGuardIntegrationTest.capacityAndDuplicateProtection | Capacity and duplicate prevention |
| SeaGuardIntegrationTest.overdueAndSosIdempotence | GPS, SOS duplicate refusal, overdue monitor, alert acknowledge/resolve, completion |
| SeaGuardIntegrationTest.validationAndAuthorization | Bean Validation, invalid schedule, officer registration blocked, object ownership, REST authorization |
| SeaGuardIntegrationTest.visibleWorkflowAndForms | Thymeleaf forms, officer review, passenger trip, notification pages |

## System browser profile
`./mvnw -Psystem-tests verify` runs BrowserWorkflowTest using ChromeDriver. It starts a separate server on a random port and captures nine real screenshots. The coding sandbox cannot bind sockets and cannot download the Selenium dependencies. The browser profile has not yet been executed successfully in that environment; do not count it in the executed result.

## Rubric mapping
Unit and integration: above. Input validation: invalid capacity, passenger data, schedule and GPS. Automated functional: MockMvc permit review and security workflow. Browser-level test is provided separately. No production MySQL instance or real Coast Guard system was used.
