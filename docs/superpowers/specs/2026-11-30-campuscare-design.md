# CampusCare — Approved Design

**Intent.** Deliver a complete Java Swing desktop application for a campus incident lab exercise: incidents are reported with a chosen notification method, subscribers observe incident status changes, and every simulated delivery is recorded. The app must be presentable and explainable, so the two behavioral patterns live in separate packages with clear interfaces.

**Goals.** All eight Figma screens (Overview, Incidents, Create, Details, Notifications, Subscribers, Observer Demo, Settings) working; SQLite persistence across restarts; real search/filters/CRUD/status transitions; Strategy and Observer demonstrably independent; Maven build; README with Mermaid UML.

**Non-goals.** No web/React/Spring/Android UI, no real email/SMS/network delivery, no user accounts or authentication, no sidebar navigation, no design-system edits in Figma.

**Constraints (from `CampusCare.md`, `figma.md`, and the Figma file).**
- Java 17+, Swing, Maven, SQLite via JDBC, prepared statements.
- Figma is the primary UI reference: 1440×900 top navigation (not sidebar), lime-green accent `#A8EF68`, dark green `#174B20`, surface `#F8F8F8`, white cards, Inter-like typography, soft badges.
- Keep source in the suggested `com.campuscare.*` packages; one class per file; no giant if/else for notification methods in main or GUI code.
- Sample data only seeds an empty database; it never substitutes for working features.

**Approaches considered.**
1. Standard Maven multi-package Swing app with SQLite, patterns isolated in `strategy` and `observer`, UI coordinated by one `ApplicationController` with CardLayout. Chosen: matches the spec's architecture, is easy to defend in a lab, and each pattern can be tested independently.
2. Compact single-package app. Rejected: violates the explicit "separate files / clean architecture" requirement.
3. Web implementation. Rejected: explicitly forbidden by the spec.

**Decided implementation calls.**
- Navigation: top bar from Figma, not the sidebar mentioned in one section of the prompt; Figma is primary and `figma.md` permits top nav.
- Palette: Figma lime green, not the navy palette listed as "recommended" in `CampusCare.md`.
- Observer Demo operates on real incident/subscription data (required by §10 of the prompt); the Figma "Simulation" badge is kept as a visual cue with accurate wording.
- Notifications are simulated by console output plus rows in `notifications`; `NotificationService` owns strategy selection and history recording, UI never picks a concrete strategy class.
- Build uses a Maven Wrapper so no global Maven install is needed on the lab machine.
- Verification: JUnit tests for patterns and persistence, `mvnw test`, `mvnw compile`, then a GUI launch check.

**Left to the implementer.** Exact Swing layout code inside each card, the CSV export sink, and icon glyph choices; all externally visible names, signatures, colors, and table columns are pinned by `CampusCare.md` and the plan.
