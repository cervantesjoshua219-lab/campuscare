# CampusCare Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the CampusCare Java Swing desktop app with SQLite persistence, eight Figma-derived screens, and working Strategy + Observer demonstrations.

**Architecture:** A single `ApplicationController` owns the database, repositories, services and a `MainFrame` with CardLayout navigation; panels talk only to the controller. `strategy` and `observer` packages are standalone and independently tested; notification history is written by the service layer, never by the UI.

**Tech Stack:** Java 17+ (JDK 26 available), Swing, Maven Wrapper 3.9.11, `org.xerial:sqlite-jdbc:3.54.1.0`, JUnit 5.11.4, exec and shade plugins.

**Spec:** `CampusCare.md`, `figma.md`, Figma file `eJW2Ndeu7m62qlWMkHcRDA`, and `docs/superpowers/specs/2026-11-30-campuscare-design.md`.

## Global Constraints

- Desktop Java Swing only; no React/HTML/JS/web/Spring/Android.
- Java 17+, Maven, SQLite through JDBC with prepared statements and foreign keys ON.
- Package root `com.campuscare`; one public class per file; packages `app, ui, model, strategy, observer, service, database, repository, util, components`.
- Figma palette: `#DCDCDC` outer, `#F8F8F8` surface, `#FFFFFF` cards, `#A8EF68` primary, `#C4F58D`/`#BDF58C` secondary, `#174B20` dark green, `#161616` text, `#707070` muted, `#EAEAEA` border; soft red/orange/green badges.
- Top navigation with Overview, Incidents, Create Incident, Notifications, Subscribers, Observer Demo, Settings; active item is a lime pill.
- No sidebar, no `setBounds`-based whole-app layout, no fake buttons, no unresolved TODOs.
- Sample/seed data only on an empty database; data must survive restarts.

## Review Focus

- Empty or whitespace-only required form fields must be rejected before any insert — pinned by `Incident.validate()` assertions in Task 2.
- Status must move only `Reported → In Progress → Resolved`; repeats and skips must be rejected — pinned by `IncidentObserverTest.invalidTransitionsRejected` in Task 3.
- An unsubscribed observer must receive no further update — pinned by `IncidentObserverTest.unsubscribedObserverIsSilent` in Task 3.
- Data must survive process restart — pinned by `DatabaseIntegrationTest.reopenedDatabaseKeepsIncident` in Task 4.
- Search text containing quotes and `%` must not break SQL or leak other rows — pinned by `DatabaseIntegrationTest.searchHandlesSqlWildcards` in Task 4.

---

### Task 1: Maven scaffold, wrapper, database foundation

**Files:**
- Create: `pom.xml`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `.mvn/wrapper/maven-wrapper.jar`, `.gitignore`
- Create: `src/main/java/com/campuscare/database/DatabaseManager.java`
- Create: `src/test/java/com/campuscare/database/DatabaseManagerTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces: `DatabaseManager(String dbPath)`, `void initialize() throws SQLException`, `Connection connection() throws SQLException`, `int update(String sql, Object... params)`, `<T> List<T> query(String sql, RowMapper<T> mapper, Object... params)`, `<T> Optional<T> queryOne(...)`, `@FunctionalInterface RowMapper<T> { T map(ResultSet rs) throws SQLException; }`. Tests instantiate `new DatabaseManager(tempFile.toString())`; `Main` uses `new DatabaseManager("campuscare.db")`.

- [ ] **Step 1: Create `pom.xml`** with `maven.compiler.release=17`, UTF-8 source encoding, dependencies `org.xerial:sqlite-jdbc:3.54.1.0` and `org.junit.jupiter:junit-jupiter:5.11.4` (test), plugins `maven-surefire-plugin:3.5.2`, `maven-compiler-plugin:3.13.0`, `exec-maven-plugin:3.5.0` (`mainClass=com.campuscare.Main`), `maven-shade-plugin:3.6.0` (main manifest, `CampusCare.jar`).
- [ ] **Step 2: Add Maven Wrapper** by downloading the official `mvnw.cmd` from `apache/maven-wrapper` v3.3.2 and `maven-wrapper.jar` 3.3.2 from Maven Central into `.mvn/wrapper/`; set `distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.11/apache-maven-3.9.11-bin.zip` and `wrapperUrl` to the same version's jar. Add `.gitignore` for `target/`, `campuscare.db*`.
- [ ] **Step 3: Write the failing test** `DatabaseManagerTest.createsAllFiveTables` using a JUnit `@TempDir` path, calling `initialize()`, then querying `sqlite_master` for `incidents, subscribers, incident_subscriptions, notifications, activity_logs` and asserting all five exist with `PRAGMA foreign_keys` enabled on a fresh connection.
- [ ] **Step 4: Run `.\mvnw.cmd test -Dtest=DatabaseManagerTest`**; expected FAIL: class missing.
- [ ] **Step 5: Implement `DatabaseManager`** with one short-lived `Connection` per call, `PRAGMA foreign_keys=ON`, `CREATE TABLE IF NOT EXISTS` for the five tables with the columns and foreign keys from §12 of `CampusCare.md`, `ON DELETE CASCADE` on every table referencing `incidents(id)`, a `notifications.is_read INTEGER DEFAULT 0` column, and prepared statements binding every parameter.
- [ ] **Step 6: Run the test again**; expected PASS.

### Task 2: Domain models and validation

**Files:**
- Create: `src/main/java/com/campuscare/model/{IncidentStatus,IncidentPriority,IncidentCategory,Incident,Subscriber,NotificationRecord,ActivityLog}.java`
- Create: `src/test/java/com/campuscare/model/IncidentValidationTest.java`

**Interfaces:**
- Consumes: `DatabaseManager.RowMapper` not used here.
- Produces: enums with `String displayName()` and `static X fromDisplayName(String)`; `Incident implements IncidentSubject` with `List<String> validate()`, `void setStatus(IncidentStatus)` (defined in Task 3), getters/setters for `id,title,description,category,location,priority,reportedBy,notificationMethod,reportedAt,status`; `Subscriber` with `id,name,role,email,phone,department`; `NotificationRecord` with `id,incidentId,incidentTitle,method,recipient,message,createdAt,deliveryStatus,isRead`; `ActivityLog` with `id,incidentId,event,details,createdAt`. Enum display names: `IT / Internet`, `Laboratory Equipment`, `Classroom Maintenance`, `Electrical`, `Security`, `Other`; `Reported`, `In Progress`, `Resolved`; `Low`, `Medium`, `High`.

- [ ] **Step 1: Write `IncidentValidationTest`** asserting `validate()` contains an error for blank title, blank location, blank description, null category, and that a fully populated incident returns an empty list.
- [ ] **Step 2: Run the test**; expected FAIL: models missing.
- [ ] **Step 3: Implement the enums and models**; `validate()` trims strings and returns human-readable error messages; `setStatus` is added in Task 3, so leave only a placeholder there for now.
- [ ] **Step 4: Run the test again**; expected PASS.

### Task 3: Strategy and Observer patterns

**Files:**
- Create: `src/main/java/com/campuscare/strategy/{NotificationStrategy,EmailNotificationStrategy,SMSNotificationStrategy,InAppNotificationStrategy,NotificationService}.java`
- Create: `src/main/java/com/campuscare/observer/{IncidentSubject,IncidentObserver,AbstractIncidentObserver,LaboratoryTechnicianObserver,ITSupportObserver,DepartmentCoordinatorObserver,CampusSecurityObserver,MaintenanceObserver,ObserverFactory}.java`
- Create: `src/test/java/com/campuscare/strategy/NotificationServiceTest.java`
- Create: `src/test/java/com/campuscare/observer/IncidentObserverTest.java`
- Modify: `src/main/java/com/campuscare/model/Incident.java` (implement subject)

**Interfaces:**
- Consumes: `Incident`, `Subscriber` from Task 2; `NotificationRepository` from Task 4 (in tests use a stub lambda/fake, no DB).
- Produces: `NotificationStrategy { void sendNotification(Incident incident, String message); String methodName(); }`; `NotificationService(NotificationRepository)` with `setStrategy(NotificationStrategy)`, `setStrategyFor(String method)` mapping `Email/SMS/In-App` through a map, `notify(Incident, String message)`; `IncidentSubject { void subscribe(IncidentObserver); void unsubscribe(IncidentObserver); void notifyObservers(); }`; `IncidentObserver { void update(Incident, String message); String displayName(); String deliveryMethod(); }`; concrete observers take `Subscriber`; `ObserverFactory.create(Subscriber)` switches on role; `Incident.setStatus` allows only forward transitions, throws `IllegalArgumentException` otherwise, sets `lastUpdateMessage` to `"Reported → In Progress"`-style text, calls `notifyObservers()`.

- [ ] **Step 1: Write `NotificationServiceTest`** asserting each `methodName()` is exactly `Email`, `SMS`, `In-App`, and `notify()` calls `sendNotification` on the active strategy and inserts one `NotificationRecord` with matching method/recipient/message.
- [ ] **Step 2: Write `IncidentObserverTest`** with three observers: subscribe all, `setStatus(IN_PROGRESS)` → each records one update; `unsubscribe(labTech)`, `setStatus(RESOLVED)` → labTech still has one update, the others have two; add `invalidTransitionsRejected` asserting `RESOLVED` from `REPORTED` and a duplicate transition both throw.
- [ ] **Step 3: Run both tests**; expected FAIL: classes missing.
- [ ] **Step 4: Implement the strategy package**; each concrete strategy prints a distinct labelled block to `System.out`; no concrete class is referenced from models, observers, services or UI.
- [ ] **Step 5: Implement the observer package and finish `Incident.setStatus`**; observers print their received update; `Incident` holds only `List<IncidentObserver>` and calls interface methods.
- [ ] **Step 6: Run both tests**; expected PASS.

### Task 4: Repositories, services and persistence tests

**Files:**
- Create: `src/main/java/com/campuscare/repository/{IncidentRepository,SubscriberRepository,NotificationRepository,ActivityRepository}.java`
- Create: `src/main/java/com/campuscare/service/{IncidentService,SubscriberService,NotificationHistoryService,SeedData}.java`
- Create: `src/test/java/com/campuscare/repository/DatabaseIntegrationTest.java`

**Interfaces:**
- Consumes: Task 1 `DatabaseManager`, Task 2 models, Task 3 patterns.
- Produces: `IncidentRepository(DatabaseManager)` with `findAll(), findById(String), insert(Incident), update(Incident), delete(String), statusCounts(), categoryCounts(), recent(int), nextId()`; `categoryCounts()` returns `Map<IncidentCategory,int[]>` holding `{total, resolved}`. `SubscriberRepository` with `findAll(), findById(String), insert, update, delete(String), isSubscribed(String,String), subscribe(String,String), unsubscribe(String,String), findByIncident(String), count()`. `NotificationRepository` with `insert(NotificationRecord), findAll(), search(String query, String method, String status), markAllRead(), countByMethod(), unreadCount()`; `deliveryStatus` stays `Simulated`, `unreadCount()` counts `is_read = 0`, `markAllRead()` sets it to 1. `ActivityRepository` with `insert(ActivityLog), findByIncident(String), recent(int)`. `IncidentService(IncidentRepository, SubscriberRepository, NotificationRepository, ActivityRepository)` with `subscribeAll(Incident), subscribe(Incident, Subscriber), unsubscribe(Incident, Subscriber), changeStatus(Incident, IncidentStatus), findAll(), findById(String), create(Incident), delete(String)`. `SeedData.seedIfEmpty(DatabaseManager)` inserts three sample incidents and the three required subscribers only when `incidents` is empty.

- [ ] **Step 1: Write `DatabaseIntegrationTest`** with `setUp()` creating a temp `DatabaseManager` + repositories; tests: `reopenedDatabaseKeepsIncident` (insert, dispose, reopen same path, findById equal), `searchHandlesSqlWildcards` (insert title `50% "special"`, search `50%` finds it, search `nomatch` finds none), `statusCountsTrackChanges` (two incidents, one resolved → counts 1/1), `subscribeAndUnsubscribeArePersisted`, `unreadCountAndMarkAllRead`.
- [ ] **Step 2: Run the test**; expected FAIL: repositories missing.
- [ ] **Step 3: Implement repositories** with prepared statements everywhere; `nextId()` returns `INC-1001`, `INC-1002`, … based on maximum numeric suffix; `search()` uses a bound `LIKE` parameter and forces `status`/`method` filters through bound values.
- [ ] **Step 4: Implement services**; `changeStatus()` subscribes observers from the database when absent, calls `incident.setStatus`, records one notification per still-subscribed observer (recipient = observer `displayName()`, delivery method = `deliveryMethod()`) plus one `ActivityLog` row; `create()` inserts incident and an `Incident reported` activity row; creation notifications recorded by `NotificationService.notify()` use `incident.reportedBy` as recipient.
- [ ] **Step 5: Implement `SeedData`** with the spec's sample data (INC-1001 Laboratory Computer Malfunction/High/In Progress, INC-1002 Wi-Fi Connectivity Issue/Medium/Reported, INC-1003 Classroom Projector Failure/Low/Resolved) and subscribers `Laboratory Technician`, `IT Support Staff`, `Department Coordinator`, each subscribed to INC-1001.
- [ ] **Step 6: Run the test**; expected PASS.

### Task 5: Application shell and reusable components

**Files:**
- Create: `src/main/java/com/campuscare/Main.java`
- Create: `src/main/java/com/campuscare/app/ApplicationController.java`
- Create: `src/main/java/com/campuscare/ui/MainFrame.java`
- Create: `src/main/java/com/campuscare/components/{Theme,HeaderPanel,CardPanel,StatCard,StatusBadge,PriorityBadge,NotificationToast}.java`
- Create: `src/main/java/com/campuscare/util/{IDGenerator,DateUtils,UIUtils}.java`

**Interfaces:**
- Consumes: all services from Task 4.
- Produces: `ApplicationController` with `start()`, `navigate(String key)`, `openIncidentDetails(String id)`, `refreshAll()`, `createIncident(Incident draft, String method)`, `changeStatus(String id, IncidentStatus next)`, `deleteIncident(String id)`, and getters for services; `MainFrame` with `void show(String key)` and `void refreshCurrent()`; nav keys `dashboard, incidents, create, details, notifications, subscribers, observer, settings`. `Theme` exposes the exact colors above plus `Font` helpers and `JButton primaryButton(String text)`.

- [ ] **Step 1: Implement `Theme`, `CardPanel`, `StatusBadge`, `PriorityBadge`, `StatCard`, `NotificationToast`** using opaque rounded panels and `FlowLayout`/`BorderLayout`/`GridBagLayout`, no absolute positioning.
- [ ] **Step 2: Implement `HeaderPanel`** with the mark, brand, seven nav buttons (lime active pill), search and bell buttons that navigate to incidents/notifications, and the admin label.
- [ ] **Step 3: Implement `MainFrame`** with a `CardLayout` center, header on top, footer status text, size 1440×900, minimum 1280×800, `show(key)` updating the active nav pill.
- [ ] **Step 4: Implement `ApplicationController` and `Main`**; controller creates `DatabaseManager("campuscare.db")`, seeds, wires services, builds all panels (empty placeholders created in later tasks), and `Main` calls `SwingUtilities.invokeLater(() -> new ApplicationController().start())`.
- [ ] **Step 5: Verify** `.\mvnw.cmd clean compile` succeeds; then `.\mvnw.cmd exec:java` opens the window (close it after it appears).

### Task 6: Dashboard and incident management screens

**Files:**
- Create: `src/main/java/com/campuscare/ui/{DashboardPanel,IncidentManagementPanel}.java`
- Modify: `src/main/java/com/campuscare/app/ApplicationController.java` (replace placeholders)

**Interfaces:**
- Consumes: `ApplicationController` getters, `CardPanel`, `StatCard`, badges, `Theme`.
- Produces: both panels extend `JPanel` with a public `refresh()`; `DashboardPanel(ApplicationController)`, `IncidentManagementPanel(ApplicationController)`.

- [ ] **Step 1: Implement `DashboardPanel`** with the two top cards (total/status bar and lime high-priority card), resolution donut painted from live `statusCounts()`, category progress bars from `categoryCounts()`, recent incident list from `recent(5)`, and working Create Incident / View Incidents / View All / View urgent buttons.
- [ ] **Step 2: Implement `IncidentManagementPanel`** with four stat cards, search field, category/priority/status combo filters, `JTable` with columns `Incident ID | Title | Category | Location | Priority | Status | Date Reported | Actions`, view/edit/delete row actions (edit via `JDialog` form, delete via `JOptionPane` confirmation), and a working Export button writing a UTF-8 CSV to `incidents.csv` in the working directory.
- [ ] **Step 3: Verify** `.\mvnw.cmd clean compile`, launch, click through Overview → Incidents, type a search term, change each filter, edit and delete a sample incident, then re-launch to confirm the change persisted.

### Task 7: Create incident and incident details screens

**Files:**
- Create: `src/main/java/com/campuscare/ui/{CreateIncidentPanel,IncidentDetailsPanel}.java`
- Modify: `src/main/java/com/campuscare/app/ApplicationController.java`

**Interfaces:**
- Consumes: `Incident.validate()`, `ApplicationController.createIncident(Incident, String)`, `changeStatus(String, IncidentStatus)`, `openIncidentDetails(String)`.
- Produces: `CreateIncidentPanel(ApplicationController)` and `IncidentDetailsPanel(ApplicationController)` with `refresh()` and `void load(String incidentId)`.

- [ ] **Step 1: Implement `CreateIncidentPanel`** with title, category combo, location, description (with character counter), priority radio buttons, reported-by field, Email/SMS/In-App radios, Cancel, and Create Incident; validation shows the `validate()` messages in a dialog and aborts before insert; on success show confirmation, refresh dashboard/list, and open details.
- [ ] **Step 2: Implement `IncidentDetailsPanel`** with badges, title, location, description, metadata (reported by/on, category, notification method), activity timeline, Mark as In Progress / Mark as Resolved buttons, Edit incident dialog, and Subscribe / Unsubscribe controls per subscriber. Buttons disable when the transition is invalid.
- [ ] **Step 3: Verify** `.\mvnw.cmd clean compile`, launch, create an incident with Email, confirm console strategy block and notification-center row, change status twice, and confirm observer console output and activity rows.

### Task 8: Subscribers, observer demo, notification center, settings

**Files:**
- Create: `src/main/java/com/campuscare/ui/{SubscriberManagementPanel,ObserverDemoPanel,NotificationCenterPanel,SettingsPanel}.java`
- Modify: `src/main/java/com/campuscare/app/ApplicationController.java`

**Interfaces:**
- Consumes: `SubscriberRepository`, `IncidentService.subscribe/unsubscribe`, `NotificationHistoryService.search/markAllDelivered`, `ApplicationController.navigate`.
- Produces: four `JPanel` subclasses with `refresh()`; `ObserverDemoPanel.load(String incidentId)`.

- [ ] **Step 1: Implement `SubscriberManagementPanel`** with subscriber table, Add/Edit/Remove via `JDialog` (fields id, name, role, email, phone, department) and Subscribe/Unsubscribe controls choosing an incident and subscriber; confirm destructive actions.
- [ ] **Step 2: Implement `ObserverDemoPanel`** with the Figma three-column flow (subject → notify() → subscriber cards), incident and new-status combos, Simulate update and Reset (clears only the demo feed, never mutates incident data) buttons, and a live feed showing who was notified; use the real incident/subscription data and refresh displayed badges after each update.
- [ ] **Step 3: Implement `NotificationCenterPanel`** with search, method and status filters, notification cards/rows showing all eight fields, and Mark all as read.
- [ ] **Step 4: Implement `SettingsPanel`** with app information, database path, counts, and a "Reset demo data" button behind confirmation; no inert controls.
- [ ] **Step 5: Verify** `.\mvnw.cmd clean compile`, launch, add a subscriber, unsubscribe Laboratory Technician from INC-1001, simulate two status changes in Observer Demo, and confirm the feed omits that observer; open Notification Center and filter by method.

### Task 9: Documentation and final verification

**Files:**
- Create: `README.md`
- Create: `docs/uml/class-diagram.md`

**Interfaces:**
- Consumes: the finished code.

- [ ] **Step 1: Write `README.md`** covering overview, features, technologies, install/run (`.\mvnw.cmd clean compile`, `.\mvnw.cmd exec:java`, shaded jar), architecture, Strategy and Observer explanations, the ten-step demonstration workflow from §17, and database structure.
- [ ] **Step 2: Write `docs/uml/class-diagram.md`** with a Mermaid `classDiagram` showing `NotificationStrategy`, its three implementations, `NotificationService`, `IncidentSubject`, `IncidentObserver`, `Incident`, the five concrete observers, `IncidentService`, `Subscriber`, and the four repositories with interface implementation, associations and dependencies.
- [ ] **Step 3: Run `.\mvnw.cmd clean test`**; expected PASS for all tests.
- [ ] **Step 4: Run `.\mvnw.cmd clean package`**; expected BUILD SUCCESS and `target/CampusCare.jar`.
- [ ] **Step 5: Launch the app** with `.\mvnw.cmd exec:java`, walk the §17 demonstration, and close it; report any deviation.
