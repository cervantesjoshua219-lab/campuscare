# PROJECT: CampusCare – Campus Incident Notification & Response Management System

You are a senior Java developer, software architect, and UI implementation specialist.

Your task is to develop a complete, functional, professional desktop application using **Java Swing** based on the UI/UX design provided in my Figma project.

The application is for a school laboratory exercise demonstrating two Behavioral Design Patterns:

1. Strategy Pattern
2. Observer Pattern

The application must be functional, properly structured, easy to understand, and suitable for a school presentation and code defense.

---

# 1. TECHNOLOGY REQUIREMENTS

Use the following technologies:

- Programming Language: Java
- GUI Framework: Java Swing
- Layout Management: Java Swing Layout Managers
- Database: SQLite (if feasible for persistence)
- Database Access: JDBC
- Build System: Maven
- Icons: Use appropriate icons where available, preferably using a lightweight icon library or simple custom icons.
- Java Version: Java 17 or higher

The application must run as a desktop application.

Do not use:

- React
- React Native
- Expo
- HTML/CSS web interfaces
- JavaScript
- Web applications
- Spring Boot
- Android applications

This must be an actual Java Swing desktop application.

---

# 2. FIGMA DESIGN REFERENCE

Use my Figma design as the primary UI reference.

Figma URL:

[PASTE YOUR FIGMA DESIGN LINK HERE]

If Figma MCP is available, inspect the actual design, pages, layouts, colors, typography, spacing, icons, components, and navigation before implementing.

If Figma MCP is unavailable, use the provided design screenshots or descriptions as your reference.

Do not arbitrarily redesign the application.

Preserve the Figma design's:

- Color palette
- Sidebar design
- Navigation structure
- Card styles
- Spacing
- Typography
- Table design
- Buttons
- Status badges
- Form layouts
- Icons
- Page hierarchy

Translate the design into Java Swing components as accurately as reasonably possible.

If a particular Figma element cannot be reproduced exactly in Swing, implement the closest professional equivalent.

---

# 3. APPLICATION NAME

CampusCare

Subtitle:

Campus Incident Notification & Response Management System

Purpose:

A campus incident management application that allows authorized users to report incidents, select notification methods, monitor incident statuses, and automatically notify subscribed individuals whenever an incident status changes.

---

# 4. REQUIRED APPLICATION PAGES

Implement the following pages using a consistent desktop layout.

## A. Dashboard

The dashboard must display:

- Total incidents
- Reported incidents
- In-progress incidents
- Resolved incidents

Include:

- Recent incident table
- Incident statistics
- Recent activity
- Quick actions
- Create Incident button

The dashboard statistics must update based on the actual incident data.

## B. Incident Management

Create a complete incident management interface.

Functionalities:

- View all incidents
- Search incidents
- Filter by priority
- Filter by status
- Filter by category
- View incident details
- Update incident status
- Edit incident information
- Delete incidents with confirmation

Incident table columns:

- Incident ID
- Title
- Category
- Location
- Priority
- Status
- Date Reported
- Actions

## C. Create Incident

Create a functional form with the following fields:

- Incident Title
- Description
- Category
- Location
- Priority
- Reported By
- Notification Method

Categories:

- IT / Internet
- Laboratory Equipment
- Classroom Maintenance
- Electrical
- Security
- Other

Priorities:

- Low
- Medium
- High

Notification methods:

- Email
- SMS
- In-App

The user must be able to select a notification method using radio buttons, dropdown selection, or selectable cards.

Validate all required fields.

When submitting:

1. Validate the form.
2. Generate a unique incident ID.
3. Create the incident.
4. Save the incident to the database.
5. Execute the selected notification strategy.
6. Display a confirmation dialog.
7. Refresh the dashboard and incident list.
8. Open the incident details page or provide a way to view the newly created incident.

The notification must be simulated through console output and/or the application's notification history.

Example:

[EMAIL NOTIFICATION]
Incident: Laboratory Computer Malfunction
Incident ID: INC-1001
Location: Computer Laboratory 1
Priority: High
Message: A new incident has been reported.

---

# 5. STRATEGY PATTERN IMPLEMENTATION

The Strategy Pattern must be implemented properly using separate classes.

Create an interface:

NotificationStrategy

It must define an appropriate notification method, for example:

sendNotification(Incident incident, String message)

Create the following concrete strategies:

EmailNotificationStrategy

SMSNotificationStrategy

InAppNotificationStrategy

Each strategy must have its own implementation.

Example simulated outputs:

EmailNotificationStrategy:

Simulate sending an email notification.

SMSNotificationStrategy:

Simulate sending an SMS notification.

InAppNotificationStrategy:

Simulate displaying an in-app notification.

Create a context class:

NotificationService

The context must hold a NotificationStrategy.

It must allow the strategy to be changed dynamically using a method such as:

setStrategy(NotificationStrategy strategy)

It must execute the currently selected strategy through a method such as:

notify(Incident incident, String message)

IMPORTANT:

Do not place notification-specific logic inside the main application class.

Do not create a giant if-else or switch statement for all notification methods.

Each strategy must remain independent.

The main incident management logic must not depend directly on the concrete strategy classes.

The selected notification method should be configurable and interchangeable.

Demonstrate that changing from Email to SMS or In-App does not require changing the Incident class or the Observer implementation.

---

# 6. OBSERVER PATTERN IMPLEMENTATION

Implement the Observer Pattern properly.

Create an interface:

IncidentObserver

It must define a method such as:

update(Incident incident, String message)

Create a Subject interface:

IncidentSubject

It must define:

subscribe(IncidentObserver observer)

unsubscribe(IncidentObserver observer)

notifyObservers()

Create a concrete implementation:

Incident

The Incident class must maintain a collection of observers.

Whenever the incident's status changes, the Incident must notify all subscribed observers automatically.

The Incident class must not directly call specific subscriber classes.

Use observer registration and notification through interfaces.

Create concrete observers:

LaboratoryTechnicianObserver

ITSupportObserver

DepartmentCoordinatorObserver

Optionally create:

CampusSecurityObserver

MaintenanceObserver

Each observer must receive and display the incident update.

For demonstration purposes, notifications can be simulated using console output and a GUI notification history panel.

Example:

====================================
INCIDENT STATUS UPDATE
====================================
Incident ID: INC-1001
Title: Laboratory Computer Malfunction
Status: Reported → In Progress

NOTIFYING SUBSCRIBERS:

Laboratory Technician received update.
IT Support Staff received update.
Department Coordinator received update.

====================================

When an observer unsubscribes, that observer must no longer receive future updates.

---

# 7. INTEGRATION OF BOTH PATTERNS

The Strategy Pattern and Observer Pattern must work together.

Implement this workflow:

1. The user creates a new incident.
2. The user selects Email, SMS, or In-App notification.
3. The application selects the corresponding NotificationStrategy.
4. NotificationService executes the strategy.
5. Subscribers register themselves as observers of the incident.
6. The user changes the incident status.
7. Incident notifies all registered observers.
8. All currently subscribed observers receive the update.
9. Unsubscribed observers receive nothing.
10. The system records the notification activity in the notification history.

The selected strategy for incident creation notifications must be independent of the Observer mechanism.

Do not tightly couple the two patterns.

---

# 8. INCIDENT DETAILS PAGE

Implement an incident details screen.

Display:

- Incident ID
- Title
- Description
- Category
- Location
- Priority
- Current status
- Date created
- Reported by
- Notification method

Provide status buttons:

- Mark as In Progress
- Mark as Resolved

Implement a status progression:

Reported → In Progress → Resolved

When the status changes:

1. Update the incident.
2. Notify observers automatically.
3. Record the update in the activity history.
4. Refresh the incident details.
5. Update dashboard statistics.
6. Show a notification or confirmation.

Prevent invalid or duplicate status transitions where appropriate.

---

# 9. SUBSCRIBER MANAGEMENT

Create a subscriber management page.

The application must allow:

- Viewing subscribers
- Adding subscribers
- Editing subscriber details
- Removing subscribers
- Subscribing a subscriber to an incident
- Unsubscribing a subscriber from an incident

Subscriber fields:

- Subscriber ID
- Name
- Role
- Email
- Phone Number
- Department

Create at least these sample subscribers:

1. Laboratory Technician
2. IT Support Staff
3. Department Coordinator

Use concrete observer classes for the required demonstration.

Allow observers to subscribe to specific incidents rather than subscribing globally to all incidents.

Make subscription changes functional.

---

# 10. OBSERVER PATTERN DEMONSTRATION PAGE

Create a dedicated page to demonstrate the Observer Pattern clearly for the laboratory presentation.

Display:

Selected Incident:

Laboratory Computer Malfunction

Current Status:

Reported

Subscribed Observers:

- Laboratory Technician
- IT Support Staff
- Department Coordinator

Provide controls:

- Subscribe
- Unsubscribe
- Change Status to In Progress
- Change Status to Resolved

Show a notification feed.

When the incident status changes, the interface should visibly show which observers received the update.

For example:

STATUS CHANGED:

Reported → In Progress

OBSERVER NOTIFICATIONS:

✓ Laboratory Technician
✓ IT Support Staff
✓ Department Coordinator

After unsubscribing Laboratory Technician:

STATUS CHANGED:

In Progress → Resolved

OBSERVER NOTIFICATIONS:

✓ IT Support Staff
✓ Department Coordinator

Laboratory Technician must not appear as a recipient.

This page is especially important because the instructor must be able to easily verify that the Observer Pattern is actually implemented.

---

# 11. NOTIFICATION CENTER

Implement a notification history page.

Record notification events.

Fields:

- Notification ID
- Incident ID
- Incident Title
- Notification Method
- Recipient
- Message
- Date and Time
- Notification Status

Display notification methods:

- Email
- SMS
- In-App

Since the notifications are simulated, use a delivery status such as:

- Simulated
- Sent
- Delivered

Include search and filtering functionality.

---

# 12. DATABASE

Use SQLite with JDBC if practical.

Create tables for:

incidents

subscribers

incident_subscriptions

notifications

activity_logs

Create proper primary keys and foreign keys.

Use prepared statements.

Create a DatabaseManager class responsible for:

- Database connection
- Database initialization
- SQL execution
- Data retrieval

Use a repository or DAO structure to keep database logic separate from GUI code.

If a database integration fails during development, do not silently replace the application with static data.

Fix the database implementation.

The application must preserve incident data when it is restarted.

---

# 13. PROJECT ARCHITECTURE

Organize the source code into packages.

Suggested structure:

src/main/java/com/campuscare/

    Main.java

    app/
        ApplicationController.java

    ui/
        MainFrame.java
        DashboardPanel.java
        IncidentManagementPanel.java
        CreateIncidentPanel.java
        IncidentDetailsPanel.java
        NotificationCenterPanel.java
        SubscriberManagementPanel.java
        ObserverDemoPanel.java
        SettingsPanel.java

    model/
        Incident.java
        Subscriber.java
        NotificationRecord.java
        IncidentStatus.java
        IncidentPriority.java
        IncidentCategory.java

    strategy/
        NotificationStrategy.java
        EmailNotificationStrategy.java
        SMSNotificationStrategy.java
        InAppNotificationStrategy.java
        NotificationService.java

    observer/
        IncidentSubject.java
        IncidentObserver.java
        LaboratoryTechnicianObserver.java
        ITSupportObserver.java
        DepartmentCoordinatorObserver.java
        CampusSecurityObserver.java

    service/
        IncidentService.java
        SubscriberService.java
        NotificationHistoryService.java

    database/
        DatabaseManager.java

    repository/
        IncidentRepository.java
        SubscriberRepository.java
        NotificationRepository.java

    util/
        IDGenerator.java
        DateUtils.java
        UIUtils.java

    components/
        Sidebar.java
        HeaderPanel.java
        StatCard.java
        StatusBadge.java
        PriorityBadge.java
        NotificationToast.java

Create separate files for the classes.

Do not place the entire application in Main.java.

Do not combine all the patterns into one class.

Keep the application architecture clean and understandable.

---

# 14. GUI IMPLEMENTATION REQUIREMENTS

Use Java Swing.

Use:

- JFrame
- JPanel
- JButton
- JLabel
- JTextField
- JTextArea
- JComboBox
- JTable
- JScrollPane
- JTabbedPane if necessary
- JDialog
- JOptionPane

Use appropriate layout managers:

- BorderLayout
- GridBagLayout
- CardLayout
- BoxLayout
- FlowLayout

Avoid relying on absolute positioning using setBounds for the entire application.

Implement a main window with:

- Fixed sidebar
- Top header
- Main content panel

Use CardLayout or another clean navigation architecture to switch pages.

Make the application visually polished.

Implement reusable UI components for:

- Cards
- Status badges
- Priority badges
- Buttons
- Tables
- Dialogs

Use consistent colors.

Recommended palette:

Primary Navy: #1E3A8A

Primary Blue: #2563EB

Accent Teal: #14B8A6

Background: #F8FAFC

Surface: #FFFFFF

Text: #0F172A

Muted Text: #64748B

High Priority: #DC2626

Medium Priority: #F59E0B

Low Priority: #16A34A

Reported: #2563EB

In Progress: #F59E0B

Resolved: #16A34A

Implement a consistent font system.

Use proper spacing and padding.

Use readable table headers.

Ensure that the interface does not become cramped.

---

# 15. FUNCTIONALITY REQUIREMENTS

All buttons must work.

All navigation must work.

All forms must validate inputs.

All tables must display actual application data.

Search must work.

Filters must work.

Incident creation must work.

Incident status updates must work.

Subscriber management must work.

Subscribe and unsubscribe must work.

Notification strategies must work.

Observer notifications must work automatically.

The notification history must be updated.

Dashboard statistics must be calculated from real data.

Use sample/demo data only for initial demonstration, not as a replacement for functional features.

---

# 16. CODE QUALITY REQUIREMENTS

Follow object-oriented programming principles.

Use:

- Encapsulation
- Abstraction
- Interfaces
- Polymorphism
- Separation of concerns

Use meaningful names.

Add comments to explain important parts of the Strategy Pattern and Observer Pattern.

Avoid unnecessary complexity.

Do not overengineer the project.

Keep the code easy for college students to understand and explain.

Handle errors appropriately.

Use try-catch where necessary.

Do not leave unfinished TODOs.

Do not create fake buttons that have no functionality.

---

# 17. DEMONSTRATION WORKFLOW

Make the following workflow easy to demonstrate:

STEP 1:

Open the Dashboard.

STEP 2:

Create a new incident.

Example:

Title: Laboratory Computer Malfunction

Description: One computer in Laboratory 1 is not booting.

Location: Computer Laboratory 1

Category: Laboratory Equipment

Priority: High

Notification Method: Email

STEP 3:

Submit the incident.

Demonstrate the EmailNotificationStrategy.

STEP 4:

Open the incident details.

STEP 5:

Subscribe:

- Laboratory Technician
- IT Support Staff
- Department Coordinator

STEP 6:

Change status from Reported to In Progress.

Demonstrate that all three observers automatically receive the notification.

STEP 7:

Unsubscribe the Laboratory Technician.

STEP 8:

Change status from In Progress to Resolved.

Demonstrate that only IT Support Staff and Department Coordinator receive the update.

STEP 9:

Open the Notification Center.

Demonstrate the recorded notifications.

STEP 10:

Demonstrate changing notification strategies using another incident.

For example:

Incident 2 → SMS

Incident 3 → In-App

Show that the strategy is interchangeable.

---

# 18. README AND DOCUMENTATION

Generate a README.md containing:

- Project overview
- Features
- Technologies used
- Installation instructions
- How to run the application
- Project architecture
- Strategy Pattern explanation
- Observer Pattern explanation
- Demonstration instructions
- Database structure

Also provide a UML class diagram.

Use Mermaid class diagram syntax in a documentation file.

The diagram must show:

- NotificationStrategy
- EmailNotificationStrategy
- SMSNotificationStrategy
- InAppNotificationStrategy
- NotificationService
- IncidentSubject
- IncidentObserver
- Incident
- Concrete Observer classes
- IncidentService
- Subscriber
- Repository classes

Clearly show interface implementations, inheritance, associations, and dependencies.

---

# 19. BUILD AND RUN REQUIREMENTS

Make sure the project can be run using Maven.

Provide instructions such as:

mvn clean compile

mvn exec:java

If necessary, configure the Maven exec plugin.

Ensure the application launches from the Main class.

If feasible, provide a runnable JAR build configuration.

---

# 20. DEVELOPMENT WORKFLOW

Before implementing:

1. Inspect the existing project directory.
2. Inspect the Figma design if MCP access is available.
3. Identify existing source code.
4. Create a proper implementation plan.
5. Implement the architecture.
6. Implement the database.
7. Implement the Strategy Pattern.
8. Implement the Observer Pattern.
9. Implement the GUI.
10. Integrate both patterns.
11. Test all features.
12. Fix compilation errors.
13. Verify the application runs.
14. Update the README.

Do not stop after generating the architecture.

Do not stop after creating the UI mockup.

Actually implement the application.

If a task is too large, divide it into phases and complete each phase while preserving a working project.

Before finishing, run the project and fix any errors.

---

# FINAL GOAL

Deliver a complete Java Swing desktop application called CampusCare that follows my Figma design and demonstrates the Strategy Pattern and Observer Pattern through a fully functional incident management workflow.

The final application must be suitable for:

- Laboratory submission
- Group presentation
- Video demonstration
- UML documentation
- Code explanation
- Behavioral Design Pattern evaluation

Prioritize functionality, visual quality, clean architecture, and ease of explanation.

Start by inspecting the project and Figma reference, then implement the application systematically.