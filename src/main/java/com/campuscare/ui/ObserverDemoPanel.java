package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.CardPanel;
import com.campuscare.components.StatusBadge;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.Subscriber;
import com.campuscare.observer.ObserverFactory;
import com.campuscare.util.UIUtils;

/** Three-column Observer pattern demo driven by real incidents and subscriptions. */
public class ObserverDemoPanel extends JPanel implements RefreshablePanel {

    private final ApplicationController controller;
    private final JComboBox<String> incidentBox = new JComboBox<>();
    private final JComboBox<String> statusBox = new JComboBox<>();
    private final JPanel subjectBody = new JPanel();
    private final JPanel observerBody = new JPanel();
    private final JPanel feed = new JPanel();
    private String currentId;
    private boolean refreshing;
    private final List<String> feedItems = new ArrayList<>();

    public ObserverDemoPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Observer Pattern Demo");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);
        heading.add(title, BorderLayout.NORTH);
        heading.add(UIUtils.muted("Subject → notify() → subscribed observers (live data)"), BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(UIUtils.muted("Incident"));
        controls.add(incidentBox);
        controls.add(UIUtils.muted("New status"));
        controls.add(statusBox);
        JButton simulate = Theme.primaryButton("Simulate update");
        simulate.addActionListener(e -> simulate());
        JButton reset = Theme.secondaryButton("Reset feed");
        reset.addActionListener(e -> {
            feedItems.clear();
            renderFeed();
            controller.frame().message("Demo feed cleared; incident data unchanged.");
        });
        controls.add(simulate);
        controls.add(reset);
        top.add(controls, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 3, 14, 0));
        columns.setOpaque(false);
        CardPanel subjectCard = new CardPanel("1 · Subject");
        subjectBody.setLayout(new BoxLayout(subjectBody, BoxLayout.Y_AXIS));
        subjectCard.body().add(subjectBody, BorderLayout.CENTER);
        columns.add(subjectCard);

        CardPanel notifyCard = new CardPanel("2 · notify()");
        JLabel arrow = new JLabel("→", JLabel.CENTER);
        arrow.setFont(Theme.boldFont(64));
        arrow.setForeground(Theme.DARK);
        notifyCard.body().add(arrow, BorderLayout.CENTER);
        notifyCard.body().add(UIUtils.muted("setStatus() calls notifyObservers()"), BorderLayout.SOUTH);
        columns.add(notifyCard);

        CardPanel observerCard = new CardPanel("3 · Subscribers");
        observerBody.setLayout(new BoxLayout(observerBody, BoxLayout.Y_AXIS));
        observerCard.body().add(new JScrollPane(observerBody), BorderLayout.CENTER);
        columns.add(observerCard);
        add(columns, BorderLayout.CENTER);

        CardPanel feedCard = new CardPanel("Notification feed");
        feed.setLayout(new BoxLayout(feed, BoxLayout.Y_AXIS));
        feedCard.body().add(new JScrollPane(feed), BorderLayout.CENTER);
        add(feedCard, BorderLayout.SOUTH);

        incidentBox.addActionListener(e -> {
            if (refreshing) {
                return;
            }
            currentId = incidentId((String) incidentBox.getSelectedItem());
            refresh();
        });
        refresh();
    }

    public void load(String incidentId) {
        currentId = incidentId;
        refresh();
    }

    @Override
    public void refresh() {
        refreshing = true;
        try {
            refreshInternal();
        } finally {
            refreshing = false;
        }
    }

    private void refreshInternal() {
        String selectedLabel = currentId == null ? null : (String) incidentBox.getSelectedItem();
        incidentBox.removeAllItems();
        for (Incident incident : controller.incidentService().findAll()) {
            incidentBox.addItem(incident.getId() + " — " + incident.getTitle());
        }
        if (selectedLabel != null) {
            incidentBox.setSelectedItem(selectedLabel);
        }
        if (currentId == null && incidentBox.getItemCount() > 0) {
            currentId = incidentId((String) incidentBox.getItemAt(0));
            incidentBox.setSelectedIndex(0);
        }
        if (currentId == null) {
            subjectBody.removeAll();
            subjectBody.add(UIUtils.muted("No incidents available."));
            observerBody.removeAll();
            statusBox.removeAllItems();
            revalidate();
            return;
        }

        Incident incident = controller.incidentRepository().findById(currentId).orElse(null);
        if (incident == null) {
            return;
        }
        subjectBody.removeAll();
        JLabel name = new JLabel(incident.getTitle());
        name.setFont(Theme.boldFont(15));
        name.setForeground(Theme.TEXT);
        subjectBody.add(name);
        subjectBody.add(Box.createVerticalStrut(8));
        subjectBody.add(UIUtils.muted("ID: " + incident.getId()));
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusRow.setOpaque(false);
        statusRow.add(UIUtils.muted("Current status:"));
        statusRow.add(new StatusBadge(incident.getStatus()));
        subjectBody.add(statusRow);
        subjectBody.add(UIUtils.muted("Location: " + incident.getLocation()));
        subjectBody.revalidate();

        statusBox.removeAllItems();
        IncidentStatus next = nextStatus(incident.getStatus());
        if (next != null) {
            statusBox.addItem(next.displayName());
        } else {
            statusBox.addItem("Resolved — no further transitions");
        }

        observerBody.removeAll();
        for (Subscriber subscriber : controller.subscriberService().findAll()) {
            boolean subscribed = controller.incidentService().isSubscribed(currentId, subscriber.getId());
            JPanel card = new JPanel(new BorderLayout(6, 2));
            card.setOpaque(true);
            card.setBackground(Theme.CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                    Theme.cardBorder(), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            JPanel nameRow = new JPanel(new BorderLayout(6, 0));
            nameRow.setOpaque(false);
            nameRow.add(new JLabel(subscriber.getName()), BorderLayout.CENTER);
            JButton toggle = Theme.secondaryButton(subscribed ? "Unsubscribe" : "Subscribe");
            toggle.addActionListener(e -> {
                if (controller.incidentService().isSubscribed(currentId, subscriber.getId())) {
                    controller.incidentService().unsubscribe(incident, subscriber);
                } else {
                    controller.incidentService().subscribe(incident, subscriber);
                }
                refresh();
            });
            nameRow.add(toggle, BorderLayout.EAST);
            card.add(nameRow, BorderLayout.NORTH);
            card.add(UIUtils.muted("Role: " + subscriber.getRole()), BorderLayout.CENTER);
            card.add(UIUtils.muted("Delivery: " + ObserverFactory.create(subscriber).deliveryMethod()),
                    BorderLayout.SOUTH);
            observerBody.add(card);
            observerBody.add(Box.createVerticalStrut(8));
        }
        if (observerBody.getComponentCount() == 0) {
            observerBody.add(UIUtils.muted("No subscribers defined."));
        }
        observerBody.revalidate();
        renderFeed();
    }

    private void simulate() {
        if (currentId == null || statusBox.getItemCount() == 0) {
            return;
        }
        String value = (String) statusBox.getSelectedItem();
        IncidentStatus next = IncidentStatus.fromDisplayName(value);
        if (next == IncidentStatus.RESOLVED && value.startsWith("Resolved —")) {
            return;
        }
        List<String> notified = controller.changeStatus(currentId, next);
        feedItems.add("notify() sent: " + incidentTitle(currentId) + " → " + next.displayName()
                + " | recipients: " + (notified.isEmpty() ? "none" : String.join(", ", notified)));
        renderFeed();
        controller.frame().message("Simulated status change for " + currentId + ".");
    }

    private void renderFeed() {
        feed.removeAll();
        if (feedItems.isEmpty()) {
            feed.add(UIUtils.muted("No updates simulated yet."));
        }
        for (String item : feedItems) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
            row.add(new JLabel(item), BorderLayout.CENTER);
            feed.add(row);
        }
        feed.revalidate();
        feed.repaint();
    }

    private String incidentTitle(String id) {
        return controller.incidentRepository().findById(id)
                .map(Incident::getTitle).orElse(id);
    }

    private static String incidentId(String label) {
        return label == null ? null : label.split(" — ", 2)[0];
    }

    private static IncidentStatus nextStatus(IncidentStatus current) {
        if (current == IncidentStatus.REPORTED) {
            return IncidentStatus.IN_PROGRESS;
        }
        if (current == IncidentStatus.IN_PROGRESS) {
            return IncidentStatus.RESOLVED;
        }
        return null;
    }
}
