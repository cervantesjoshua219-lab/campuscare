# CampusCare

CampusCare is a Java Swing desktop application for reporting, tracking and notifying campus incidents. It implements two behavioral design patterns — **Strategy** for notification delivery and **Observer** for status-change subscribers — on top of SQLite persistence.

## Features

- Eight working screens: Overview, Incidents, Create Incident, Incident Details, Notifications, Subscribers, Observer Demo and Settings.
- Incident CRUD with validation, search, category/priority/status filters and UTF-8 CSV export.
- Strict status progression: `Reported → In Progress → Resolved` (repeats and skips are rejected).
- Subscriber CRUD and per-incident subscribe/unsubscribe.
- Notification history with search/filtering and "mark all as read".
- Dashboard statistics, resolution donut and category bars computed from live data.
- Console output for each simulated notification, plus a database record in `notifications`.
- Observer Demo driven by real subscriptions, with a feed that shows exactly who was notified.

## Technologies

- Java 17+ (JDK 26 used during development)
- Java Swing with layout managers only (no absolute positioning)
- Maven Wrapper (Maven 3.9.11)
- SQLite via `org.xerial:sqlite-jdbc:3.54.1.0`
- JUnit 5.11.4

## Run

From the project root on Windows:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-26.0.1'   # use your JDK path
cmd.exe /c mvnw.cmd clean test
cmd.exe /c mvnw.cmd exec:java
```

On macOS/Linux with a global Maven install:

```bash
mvn clean test
mvn exec:java
```

To build a runnable jar:

```powershell
cmd.exe /c mvnw.cmd clean package
java -jar target/CampusCare.jar
```

The database file `campuscare.db` is created in the working directory on first launch and seeded with three sample incidents and three observers only when it is empty. Data survives restarts. Use **Settings → Reset demo data** to restore the sample dataset.

## Architecture

```
app/ApplicationController      wires services and screens; panels never touch JDBC directly
ui/                            one JPanel per screen + shared dialogs
components/                    palette, cards, badges, buttons, top navigation, toast
model/                         Incident, Subscriber, NotificationRecord, ActivityLog, enums
repository/                    JDBC DAOs using prepared statements
service/                       transaction-level coordination, history queries, seed data
strategy/                      NotificationStrategy + three concrete strategies + NotificationService
observer/                      IncidentSubject/IncidentObserver + five concrete observers + factory
database/DatabaseManager       connection lifecycle, schema creation, query/update helpers
```

### Strategy

`NotificationStrategy` declares `sendNotification(Incident, String)` and `methodName()`. `EmailNotificationStrategy`, `SMSNotificationStrategy` and `InAppNotificationStrategy` each print a distinct simulated delivery block. `NotificationService` holds a map of strategies, selects one via `setStrategyFor(String)` and records every simulated delivery through `NotificationRepository`. Neither the UI nor the models reference a concrete strategy class.

### Observer

`Incident` implements `IncidentSubject` and holds a list of `IncidentObserver`s. `setStatus()` permits only the next forward transition, sets a message such as `Reported → In Progress` and calls `notifyObservers()`. Concrete observers derive from `AbstractIncidentObserver`, choose a delivery method and are created from `Subscriber` records by `ObserverFactory`. `IncidentService.changeStatus()` attaches the observers that are subscribed in the database, applies the transition, and persists one notification per remaining observer. Unsubscribing an observer stops future updates immediately.

A Mermaid class diagram is in [`docs/uml/class-diagram.md`](docs/uml/class-diagram.md).

## Database

| Table | Purpose |
| --- | --- |
| `incidents` | Incident fields, status, reported-by, chosen notification method |
| `subscribers` | Observer identity, role, contact details |
| `incident_subscriptions` | Many-to-many link between incidents and subscribers |
| `notifications` | Simulated delivery history; `is_read` tracks UI read state |
| `activity_logs` | Per-incident timeline of reports, edits and status changes |

Foreign keys are enabled on every connection and dependent rows cascade when an incident or subscriber is deleted.

## Demonstration workflow

1. Launch the app; the Overview screen shows seeded statistics.
2. Open **Create Incident**, enter a title, description, location, category and reporter, choose **Email**, and submit.
3. Watch the console for the email strategy block; the new incident's details open automatically.
4. In **Incident Details**, confirm Laboratory Technician, IT Support Staff and Department Coordinator are subscribed.
5. Click **Mark as In Progress** — console output and notification history show all three observers.
6. Unsubscribe **Laboratory Technician** on the details screen.
7. Click **Mark as Resolved** — only IT Support Staff and Department Coordinator receive the update.
8. Open **Notification Center** and filter by method or delivery status.
9. Open **Observer Demo**, pick an incident, use **Simulate update** and compare the feed with the subscriber cards; **Reset feed** clears only the feed.
10. Create another incident using **SMS** or **In-App** to demonstrate strategy switching, or use **Incidents → Export CSV** to show the stored data.

## Tests

```powershell
cmd.exe /c mvnw.cmd clean test
```

Covered: schema creation and foreign keys, field validation, exact strategy names and recording, valid/invalid status transitions, unsubscribe silence, persistence across reopen, SQL wildcard-safe search, subscription persistence, read-state handling, seed idempotency and status-change recipients.

## Notes

- Notifications are simulated: no email, SMS or network request is sent.
- Only an empty database is seeded; an existing database is never overwritten on startup.
- Observer Demo Reset intentionally does not undo status changes, because those changes are real persisted data.
