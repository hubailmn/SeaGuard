# Agile and Git evidence

Private repository: https://github.com/hubailmn/SeaGuard. The authenticated account was confirmed as hubailmn. All eight issues below were created through GitHub's connected API. Local Git milestones use the original Phase 1 backlog. Local compilation succeeded before merging every implementation milestone. Remote Git transport is blocked by DNS in the coding environment, so local merges are not GitHub PR reviews.

| Backlog | Feature | GitHub issue | Local branch | Implemented commit |
|---|---|---|---|---|
| PB-01 | Setup, authentication | [#4](https://github.com/hubailmn/SeaGuard/issues/4) | setup/project-database; feature/f1-auth | a2a1410; 01ced8f |
| PB-02 | Boat management | [#1](https://github.com/hubailmn/SeaGuard/issues/1) | feature/f2-boats-permits | 7380c10 |
| PB-03 | Permit request | [#5](https://github.com/hubailmn/SeaGuard/issues/5) | feature/f2-boats-permits | 7380c10 |
| PB-04 | Manifest | [#3](https://github.com/hubailmn/SeaGuard/issues/3) | feature/f3-manifest | 7090619 |
| PB-05 | Officer workflow | [#8](https://github.com/hubailmn/SeaGuard/issues/8) | feature/f4-officer-dashboard | f1a75d1 |
| PB-06 | Monitoring | [#7](https://github.com/hubailmn/SeaGuard/issues/7) | feature/f5-monitoring-api | 0ecb2b4 |
| PB-07 | Passenger portal | [#6](https://github.com/hubailmn/SeaGuard/issues/6) | feature/f6-passenger-portal | 0e3902e |
| PB-08 | Testing and report | [#2](https://github.com/hubailmn/SeaGuard/issues/2) | test/minimal-suite; docs/phase2-submission | c2c4e06; documentation branch |

## Iteration outcomes
1. Weeks 8–9 planned: project and database configuration, role-based registration and login, owner boats.
2. Weeks 10–11 planned: trip permits, passenger manifests and officer review.
3. Weeks 12–13 planned: GPS, SOS, overdue scheduled monitoring, notifications and passenger portal.
4. Weeks 14–15 planned: automated tests, UI review, packaging and documentation.

The Git history records the implementation milestones, not evidence that each activity took place during the originally planned semester week. The GitHub Actions workflow runs the Java 17 Maven test and package commands. Local checks passed in a Java 21 environment targeting Java 17 bytecode.

## Remaining team evidence
Push the feature branches from an internet-enabled terminal; use the issues and pull-request template to open reviewable pull requests. A local merge is not a GitHub review. Independent teammate reviews, individual commits and presentations must come from the actual students. No review or contribution has been fabricated. Do not force-push or overwrite the existing remote main branch.
