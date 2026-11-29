package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.CardPanel;
import com.campuscare.components.StatCard;
import com.campuscare.components.Theme;
import com.campuscare.util.UIUtils;

/** Read-only app information plus a guarded demo-data reset. */
public class SettingsPanel extends JPanel implements RefreshablePanel {

    private final ApplicationController controller;
    private final JPanel counts = new JPanel(new GridLayout(1, 4, 12, 12));

    public SettingsPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JLabel title = new JLabel("Settings");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setOpaque(false);

        CardPanel info = new CardPanel("Application information");
        JPanel lines = new JPanel();
        lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
        lines.setOpaque(false);
        lines.add(UIUtils.muted("CampusCare — desktop incident management demo"));
        lines.add(UIUtils.muted("Version 1.0.0 · Java Swing · SQLite JDBC"));
        lines.add(UIUtils.muted("Behavioral patterns: Strategy (notifications) + Observer (status updates)"));
        lines.add(Box.createVerticalStrut(8));
        lines.add(UIUtils.muted("Database: campuscare.db in the working directory"));
        lines.add(UIUtils.muted("Strategy implementations: Email, SMS, In-App (simulated delivery)"));
        info.body().add(lines, BorderLayout.CENTER);
        page.add(info);
        page.add(Box.createVerticalStrut(14));

        counts.setOpaque(false);
        page.add(counts);
        page.add(Box.createVerticalStrut(14));

        CardPanel danger = new CardPanel("Demo data");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);
        row.add(UIUtils.muted("Restore the three sample incidents and observers."));
        JButton reset = Theme.secondaryButton("Reset demo data");
        reset.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Delete all incidents, subscribers and history, then seed the sample data?",
                    "Confirm reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                controller.resetDemoData();
                controller.frame().message("Demo data restored.");
            }
        });
        row.add(reset);
        danger.body().add(row, BorderLayout.CENTER);
        page.add(danger);
        add(page, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        counts.removeAll();
        counts.add(new StatCard("Incidents",
                String.valueOf(controller.incidentService().findAll().size()), "Stored records", Theme.DARK));
        counts.add(new StatCard("Subscribers",
                String.valueOf(controller.subscriberService().count()), "Observers", Theme.PRIMARY));
        counts.add(new StatCard("Notifications",
                String.valueOf(controller.notificationHistoryService().findAll().size()), "Simulated deliveries",
                Theme.BADGE_BLUE_TEXT));
        counts.add(new StatCard("Unread",
                String.valueOf(controller.notificationHistoryService().unreadCount()), "Mark all as read",
                Theme.BADGE_ORANGE_TEXT));
        counts.revalidate();
        counts.repaint();
    }
}
