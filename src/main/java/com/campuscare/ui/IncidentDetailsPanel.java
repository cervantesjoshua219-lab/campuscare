package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.CardPanel;
import com.campuscare.components.PriorityBadge;
import com.campuscare.components.StatusBadge;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.Subscriber;
import com.campuscare.util.UIUtils;

/** Incident details screen: metadata, timeline, status transitions and subscriptions. */
public class IncidentDetailsPanel extends JPanel implements RefreshablePanel {

    private final ApplicationController controller;
    private String currentId;
    private final JLabel titleLabel = new JLabel("Select an incident to view its details.");
    private final JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JTextArea description = new JTextArea(4, 40);
    private final JLabel meta = new JLabel();
    private final JPanel timeline = new JPanel();
    private final JPanel subscribers = new JPanel();
    private final JButton inProgress = Theme.secondaryButton("Mark as In Progress");
    private final JButton resolved = Theme.primaryButton("Mark as Resolved");
    private final JButton edit = Theme.secondaryButton("Edit incident");

    public IncidentDetailsPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        titleLabel.setFont(Theme.titleFont());
        titleLabel.setForeground(Theme.TEXT);
        header.add(titleLabel, BorderLayout.NORTH);
        badges.setOpaque(false);
        header.add(badges, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);

        CardPanel details = new CardPanel("Details");
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Theme.font(13));
        description.setBackground(Theme.CARD);
        details.body().add(description, BorderLayout.CENTER);
        meta.setFont(Theme.font(12));
        meta.setForeground(Theme.MUTED);
        details.body().add(meta, BorderLayout.SOUTH);
        columns.add(details);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setOpaque(false);
        CardPanel updates = new CardPanel("Activity timeline");
        timeline.setLayout(new BoxLayout(timeline, BoxLayout.Y_AXIS));
        updates.body().add(new JScrollPane(timeline), BorderLayout.CENTER);
        side.add(updates);
        side.add(Box.createVerticalStrut(14));
        CardPanel people = new CardPanel("Subscribers");
        subscribers.setLayout(new BoxLayout(subscribers, BoxLayout.Y_AXIS));
        people.body().add(new JScrollPane(subscribers), BorderLayout.CENTER);
        side.add(people);
        columns.add(side);
        add(columns, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        inProgress.addActionListener(e -> changeTo(IncidentStatus.IN_PROGRESS));
        resolved.addActionListener(e -> changeTo(IncidentStatus.RESOLVED));
        edit.addActionListener(e -> editIncident());
        actions.add(edit);
        actions.add(inProgress);
        actions.add(resolved);
        add(actions, BorderLayout.SOUTH);
    }

    public void load(String incidentId) {
        currentId = incidentId;
        refresh();
    }

    @Override
    public void refresh() {
        if (currentId == null) {
            titleLabel.setText("Select an incident to view its details.");
            badges.removeAll();
            description.setText("");
            meta.setText("");
            timeline.removeAll();
            subscribers.removeAll();
            setButtonsEnabled(false, false);
            revalidate();
            return;
        }
        Incident incident = controller.incidentRepository().findById(currentId).orElse(null);
        if (incident == null) {
            titleLabel.setText("Incident not found: " + currentId);
            return;
        }
        titleLabel.setText(incident.getId() + " — " + incident.getTitle());
        badges.removeAll();
        badges.add(new StatusBadge(incident.getStatus()));
        badges.add(new PriorityBadge(incident.getPriority()));
        description.setText(incident.getDescription());
        meta.setText("<html>Location: " + incident.getLocation()
                + "<br>Reported by: " + incident.getReportedBy()
                + "<br>Reported on: " + incident.getReportedAt()
                + "<br>Category: " + incident.getCategory().displayName()
                + "<br>Notification method: " + incident.getNotificationMethod() + "</html>");

        timeline.removeAll();
        for (var log : controller.activityRepository().findByIncident(currentId)) {
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            row.add(new JLabel(log.getCreatedAt() + "  •  " + log.getEvent()), BorderLayout.NORTH);
            row.add(UIUtils.muted(log.getDetails() == null ? "" : log.getDetails()), BorderLayout.CENTER);
            timeline.add(row);
        }
        if (timeline.getComponentCount() == 0) {
            timeline.add(UIUtils.muted("No activity recorded yet."));
        }

        subscribers.removeAll();
        for (Subscriber subscriber : controller.subscriberService().findAll()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            row.add(new JLabel(subscriber.getName() + " — " + subscriber.getRole()), BorderLayout.CENTER);
            boolean subscribed = controller.incidentService().isSubscribed(currentId, subscriber.getId());
            JButton toggle = Theme.secondaryButton(subscribed ? "Unsubscribe" : "Subscribe");
            toggle.addActionListener(e -> {
                if (controller.incidentService().isSubscribed(currentId, subscriber.getId())) {
                    controller.incidentService().unsubscribe(incident, subscriber);
                } else {
                    controller.incidentService().subscribe(incident, subscriber);
                }
                refresh();
            });
            row.add(toggle, BorderLayout.EAST);
            subscribers.add(row);
        }
        if (subscribers.getComponentCount() == 0) {
            subscribers.add(UIUtils.muted("No subscribers defined."));
        }

        setButtonsEnabled(
                incident.getStatus() == IncidentStatus.REPORTED,
                incident.getStatus() == IncidentStatus.IN_PROGRESS);
        revalidate();
        repaint();
    }

    private void setButtonsEnabled(boolean progress, boolean resolve) {
        inProgress.setEnabled(progress);
        resolved.setEnabled(resolve);
        edit.setEnabled(currentId != null);
    }

    private void changeTo(IncidentStatus next) {
        if (currentId == null) {
            return;
        }
        controller.changeStatus(currentId, next);
    }

    private void editIncident() {
        if (currentId == null) {
            return;
        }
        Incident incident = controller.incidentService().findById(currentId);
        IncidentFormDialog dialog = new IncidentFormDialog(SwingUtilities.getWindowAncestor(this), incident);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            controller.incidentService().update(incident);
            controller.refreshAll();
            controller.frame().message("Incident " + incident.getId() + " updated.");
        }
    }
}
