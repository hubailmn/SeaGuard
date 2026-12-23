# SeaGuard live demonstration
Start with the default H2 profile and fresh seed data. Use fictional accounts from README.

1. Explain the problem and product vision: owner, passenger and officer share one digital permit record.
2. Owner: sign in, register a new boat, show positive capacity and duplicate registration validation. Request a future permit, open manifest, add Ahmed using fictional national ID 1000000002, phone 0500000002, demo emergency contact and passenger email.
3. Passenger: sign in, open the assigned trip, confirm participation, show in-app notification.
4. Officer: sign in, open pending permit, review the boat and manifest, approve the permit. Demonstrate rejection reason validation on a separate pending request if time allows.
5. Owner: open the approved permit, activate it, update simulated GPS and send SOS. Officer sees the coordinates and unresolved alert, acknowledges and resolves the alert; complete the trip.
6. Show seeded overdue trip and explain the five-second scheduler; a passed return time creates one OPEN overdue alert without duplicates.
7. Demonstrate forbidden access (passenger attempting the officer dashboard) or capacity overflow. Show actual test output and the six SQL tables.
8. Present architecture, repository issues/branches, verified testing and prototype limitations.

Suggested speaking roles (not evidence of completed individual work): Assel — problem and F1; Ammar — F2; Faisal — F3/F6 and database; Meshal — F4 and UI; Mohammad — F5, tests and demo. Confirm the real assignment with the team before presenting. All five students must understand the whole workflow.
