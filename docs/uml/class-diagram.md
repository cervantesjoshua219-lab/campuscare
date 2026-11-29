# CampusCare class diagram

```mermaid
classDiagram
    class NotificationStrategy {
        <<interface>>
        +sendNotification(Incident, String)
        +methodName() String
    }

    class EmailNotificationStrategy {
        +sendNotification(Incident, String)
        +methodName() String
    }

    class SMSNotificationStrategy {
        +sendNotification(Incident, String)
        +methodName() String
    }

    class InAppNotificationStrategy {
        +sendNotification(Incident, String)
        +methodName() String
    }

    class NotificationService {
        -Map~String, NotificationStrategy~ strategies
        -NotificationStrategy active
        +setStrategy(NotificationStrategy)
        +setStrategyFor(String)
        +notify(Incident, String)
    }

    class NotificationRepository {
        <<interface>>
        +insert(NotificationRecord)
        +findAll() List~NotificationRecord~
        +search(String, String, String) List~NotificationRecord~
        +markAllRead()
        +unreadCount() int
    }

    class SqliteNotificationRepository {
        +insert(NotificationRecord)
        +findAll() List~NotificationRecord~
        +search(String, String, String) List~NotificationRecord~
        +markAllRead()
        +unreadCount() int
    }

    NotificationStrategy <|.. EmailNotificationStrategy
    NotificationStrategy <|.. SMSNotificationStrategy
    NotificationStrategy <|.. InAppNotificationStrategy
    NotificationService --> NotificationStrategy : selects
    NotificationService --> NotificationRepository : records history
    NotificationRepository <|.. SqliteNotificationRepository

    class IncidentSubject {
        <<interface>>
        +subscribe(IncidentObserver)
        +unsubscribe(IncidentObserver)
        +notifyObservers()
    }

    class IncidentObserver {
        <<interface>>
        +update(Incident, String)
        +displayName() String
        +deliveryMethod() String
    }

    class AbstractIncidentObserver {
        <<abstract>>
        #Subscriber subscriber
        +update(Incident, String)
        +displayName() String
        +deliveryMethod() String
    }

    class LaboratoryTechnicianObserver
    class ITSupportObserver
    class DepartmentCoordinatorObserver
    class CampusSecurityObserver
    class MaintenanceObserver

    class ObserverFactory {
        +create(Subscriber) AbstractIncidentObserver
    }

    class Incident {
        -List~IncidentObserver~ observers
        -IncidentStatus status
        +validate() List~String~
        +setStatus(IncidentStatus)
        +subscribe(IncidentObserver)
        +unsubscribe(IncidentObserver)
        +notifyObservers()
    }

    class Subscriber {
        +String id
        +String name
        +String role
    }

    IncidentSubject <|.. Incident
    IncidentObserver <|.. AbstractIncidentObserver
    AbstractIncidentObserver <|-- LaboratoryTechnicianObserver
    AbstractIncidentObserver <|-- ITSupportObserver
    AbstractIncidentObserver <|-- DepartmentCoordinatorObserver
    AbstractIncidentObserver <|-- CampusSecurityObserver
    AbstractIncidentObserver <|-- MaintenanceObserver
    ObserverFactory ..> AbstractIncidentObserver : creates
    ObserverFactory ..> Subscriber : reads role
    Incident o-- IncidentObserver : observers
    AbstractIncidentObserver --> Subscriber : wraps

    class IncidentRepository {
        +findAll() List~Incident~
        +findById(String) Optional~Incident~
        +insert(Incident)
        +update(Incident)
        +delete(String)
        +statusCounts() Map
    }

    class SubscriberRepository {
        +findAll() List~Subscriber~
        +findById(String) Optional~Subscriber~
        +subscribe(String, String)
        +unsubscribe(String, String)
        +findByIncident(String) List~Subscriber~
    }

    class ActivityRepository {
        +insert(ActivityLog)
        +findByIncident(String) List~ActivityLog~
    }

    class IncidentService {
        +create(Incident) Incident
        +subscribe(Incident, Subscriber)
        +unsubscribe(Incident, Subscriber)
        +changeStatus(Incident, IncidentStatus) List~String~
    }

    IncidentService --> IncidentRepository
    IncidentService --> SubscriberRepository
    IncidentService --> NotificationRepository
    IncidentService --> ActivityRepository
    IncidentService ..> ObserverFactory : creates observers
    IncidentService ..> Incident : changes status
    IncidentRepository ..> Incident
    SubscriberRepository ..> Subscriber
```
