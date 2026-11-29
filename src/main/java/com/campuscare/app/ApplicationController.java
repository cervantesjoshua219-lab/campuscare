package com.campuscare.app;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentStatus;
import com.campuscare.repository.ActivityRepository;
import com.campuscare.repository.IncidentRepository;
import com.campuscare.repository.NotificationRepository;
import com.campuscare.repository.SqliteNotificationRepository;
import com.campuscare.repository.SubscriberRepository;
import com.campuscare.service.IncidentService;
import com.campuscare.service.NotificationHistoryService;
import com.campuscare.service.SeedData;
import com.campuscare.service.SubscriberService;
import com.campuscare.strategy.NotificationService;
import com.campuscare.ui.DashboardPanel;
import com.campuscare.ui.CreateIncidentPanel;
import com.campuscare.ui.IncidentDetailsPanel;
import com.campuscare.ui.IncidentManagementPanel;
import com.campuscare.ui.MainFrame;
import com.campuscare.ui.NotificationCenterPanel;
import com.campuscare.ui.ObserverDemoPanel;
import com.campuscare.ui.SettingsPanel;
import com.campuscare.ui.SubscriberManagementPanel;

/** Wires persistence, services and screens; panels only talk to this controller. */
public class ApplicationController {

    private final DatabaseManager db;
    private final IncidentRepository incidentRepository;
    private final SubscriberRepository subscriberRepository;
    private final NotificationRepository notificationRepository;
    private final ActivityRepository activityRepository;
    private final IncidentService incidentService;
    private final SubscriberService subscriberService;
    private final NotificationHistoryService notificationHistoryService;
    private final NotificationService notificationService;
    private final MainFrame frame;
    private IncidentDetailsPanel detailsPanel;
    private ObserverDemoPanel observerDemoPanel;

    public ApplicationController() {
        db = new DatabaseManager("campuscare.db");
        incidentRepository = new IncidentRepository(db);
        subscriberRepository = new SubscriberRepository(db);
        notificationRepository = new SqliteNotificationRepository(db);
        activityRepository = new ActivityRepository(db);
        incidentService = new IncidentService(incidentRepository, subscriberRepository,
                notificationRepository, activityRepository);
        subscriberService = new SubscriberService(subscriberRepository);
        notificationHistoryService = new NotificationHistoryService(notificationRepository);
        notificationService = new NotificationService(notificationRepository);
        frame = new MainFrame(this::navigate);
    }

    public void start() {
        try {
            db.initialize();
            SeedData.seedIfEmpty(db);
        } catch (Exception e) {
            throw new IllegalStateException("Could not initialize the database", e);
        }
        frame.addScreen("dashboard", new DashboardPanel(this));
        frame.addScreen("incidents", new IncidentManagementPanel(this));
        frame.addScreen("create", new CreateIncidentPanel(this));
        detailsPanel = new IncidentDetailsPanel(this);
        frame.addScreen("details", detailsPanel);
        frame.addScreen("notifications", new NotificationCenterPanel(this));
        frame.addScreen("subscribers", new SubscriberManagementPanel(this));
        observerDemoPanel = new ObserverDemoPanel(this);
        frame.addScreen("observer", observerDemoPanel);
        frame.addScreen("settings", new SettingsPanel(this));
        frame.show("dashboard");
        frame.setVisible(true);
    }

    private JPanel placeholder(String name) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(name + " — coming next", JLabel.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    public void navigate(String key) {
        frame.show(key);
    }

    public void openIncidentDetails(String id) {
        detailsPanel.load(id);
        navigate("details");
    }

    public void refreshAll() {
        frame.refreshAll();
    }

    public Incident createIncident(Incident draft, String method) {
        draft.setNotificationMethod(method);
        Incident saved = incidentService.create(draft);
        notificationService.setStrategyFor(method);
        notificationService.notify(saved, "A new incident has been reported.");
        refreshAll();
        frame.message("Incident " + saved.getId() + " created.");
        openIncidentDetails(saved.getId());
        return saved;
    }

    public List<String> changeStatus(String id, IncidentStatus next) {
        Incident incident = incidentService.findById(id);
        List<String> notified = incidentService.changeStatus(incident, next);
        refreshAll();
        frame.message(notified.isEmpty()
                ? "Status changed to " + next.displayName() + ". No subscribers notified."
                : "Status changed to " + next.displayName() + ". Notified: " + String.join(", ", notified));
        return notified;
    }

    public void deleteIncident(String id) {
        incidentService.delete(id);
        refreshAll();
        frame.message("Incident " + id + " deleted.");
    }

    public void resetDemoData() {
        db.update("DELETE FROM notifications");
        db.update("DELETE FROM incident_subscriptions");
        db.update("DELETE FROM activity_logs");
        db.update("DELETE FROM incidents");
        db.update("DELETE FROM subscribers");
        SeedData.seedIfEmpty(db);
        refreshAll();
    }

    public IncidentService incidentService() {
        return incidentService;
    }

    public SubscriberService subscriberService() {
        return subscriberService;
    }

    public NotificationHistoryService notificationHistoryService() {
        return notificationHistoryService;
    }

    public NotificationService notificationService() {
        return notificationService;
    }

    public IncidentRepository incidentRepository() {
        return incidentRepository;
    }

    public SubscriberRepository subscriberRepository() {
        return subscriberRepository;
    }

    public NotificationRepository notificationRepository() {
        return notificationRepository;
    }

    public ActivityRepository activityRepository() {
        return activityRepository;
    }

    public DatabaseManager database() {
        return db;
    }

    public MainFrame frame() {
        return frame;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ApplicationController().start());
    }
}
