package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.CardPanel;
import com.campuscare.components.PriorityBadge;
import com.campuscare.components.StatCard;
import com.campuscare.components.StatusBadge;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;
import com.campuscare.model.IncidentStatus;
import com.campuscare.util.UIUtils;

/** Overview screen: live statistics, donut, category bars and recent incidents. */
public class DashboardPanel extends JPanel implements RefreshablePanel {

    private final ApplicationController controller;
    private final JPanel content = new JPanel(new GridBagLayout());

    public DashboardPanel(ApplicationController controller) {
        super(new BorderLayout());
        this.controller = controller;
        setBackground(Theme.SURFACE);

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(Theme.SURFACE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Overview");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);
        heading.add(title, BorderLayout.NORTH);
        heading.add(UIUtils.muted("Campus incident status at a glance"), BorderLayout.SOUTH);
        page.add(heading);
        page.add(javax.swing.Box.createVerticalStrut(18));

        content.setOpaque(false);
        page.add(content);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        content.removeAll();
        List<Incident> all = controller.incidentService().findAll();
        Map<IncidentStatus, Integer> statuses = controller.incidentRepository().statusCounts();
        Map<IncidentCategory, int[]> categories = controller.incidentRepository().categoryCounts();
        long highPriority = all.stream().filter(i -> i.getPriority() == IncidentPriority.HIGH).count();

        CardPanel overview = new CardPanel("Incident overview");
        JPanel bars = new JPanel();
        bars.setLayout(new BoxLayout(bars, BoxLayout.Y_AXIS));
        bars.setOpaque(false);
        for (IncidentStatus status : IncidentStatus.values()) {
            JPanel row = statusRow(status.displayName(), statuses.get(status), all.size(), statusColor(status));
            bars.add(row);
            bars.add(javax.swing.Box.createVerticalStrut(8));
        }
        overview.body().add(bars, BorderLayout.CENTER);
        addCard(overview, 0, 0, 1, 0.55);

        CardPanel urgent = new CardPanel("High-priority incidents");
        urgent.setBackground(Theme.PRIMARY);
        urgent.setBorder(BorderFactory.createCompoundBorder(
                Theme.pill(Theme.PRIMARY), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel big = new JLabel(String.valueOf(highPriority), JLabel.CENTER);
        big.setFont(Theme.boldFont(64));
        big.setForeground(Theme.DARK);
        urgent.body().add(big, BorderLayout.CENTER);
        JButton viewUrgent = Theme.primaryButton("View urgent incidents");
        viewUrgent.addActionListener(e -> controller.navigate("incidents"));
        urgent.body().add(viewUrgent, BorderLayout.SOUTH);
        addCard(urgent, 1, 0, 1, 0.45);

        CardPanel resolution = new CardPanel("Resolution progress");
        JPanel donutRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 10));
        donutRow.setOpaque(false);
        donutRow.add(new DonutPanel(statuses, all.size()));
        JPanel legend = new JPanel();
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setOpaque(false);
        for (IncidentStatus status : IncidentStatus.values()) {
            JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            item.setOpaque(false);
            JLabel dot = new JLabel("●");
            dot.setForeground(statusColor(status));
            dot.setFont(Theme.boldFont(14));
            item.add(dot);
            item.add(UIUtils.muted(status.displayName() + ": " + statuses.get(status)));
            legend.add(item);
        }
        donutRow.add(legend);
        resolution.body().add(donutRow, BorderLayout.CENTER);
        addCard(resolution, 0, 1, 1, 0.5);

        CardPanel breakdown = new CardPanel("Category breakdown");
        JPanel categoryBars = new JPanel();
        categoryBars.setLayout(new BoxLayout(categoryBars, BoxLayout.Y_AXIS));
        categoryBars.setOpaque(false);
        for (IncidentCategory category : IncidentCategory.values()) {
            int[] values = categories.get(category);
            categoryBars.add(statusRow(category.displayName(), values[0], all.size(), Theme.PRIMARY));
            categoryBars.add(javax.swing.Box.createVerticalStrut(6));
        }
        breakdown.body().add(categoryBars, BorderLayout.CENTER);
        addCard(breakdown, 1, 1, 1, 0.5);

        CardPanel recent = new CardPanel("Recent incidents");
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (Incident incident : controller.incidentRepository().recent(5)) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            JLabel label = new JLabel(incident.getId() + "  " + incident.getTitle());
            label.setFont(Theme.font(13));
            label.setForeground(Theme.TEXT);
            row.add(label, BorderLayout.CENTER);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            right.setOpaque(false);
            right.add(new StatusBadge(incident.getStatus()));
            JButton view = Theme.secondaryButton("View");
            view.addActionListener(e -> controller.openIncidentDetails(incident.getId()));
            right.add(view);
            row.add(right, BorderLayout.EAST);
            list.add(row);
        }
        recent.body().add(list, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton create = Theme.primaryButton("Create Incident");
        create.addActionListener(e -> controller.navigate("create"));
        JButton viewAll = Theme.secondaryButton("View All");
        viewAll.addActionListener(e -> controller.navigate("incidents"));
        actions.add(viewAll);
        actions.add(create);
        recent.body().add(actions, BorderLayout.SOUTH);
        addCard(recent, 0, 2, 2, 0.4);

        CardPanel activityCard = new CardPanel("Recent activity");
        JPanel activityRows = new JPanel();
        activityRows.setLayout(new BoxLayout(activityRows, BoxLayout.Y_AXIS));
        activityRows.setOpaque(false);
        for (var log : controller.activityRepository().recent(5)) {
            activityRows.add(UIUtils.muted(log.getCreatedAt() + "  •  " + log.getIncidentId()
                    + "  •  " + log.getEvent() + (log.getDetails() == null ? "" : " — " + log.getDetails())));
            activityRows.add(javax.swing.Box.createVerticalStrut(4));
        }
        if (activityRows.getComponentCount() == 0) {
            activityRows.add(UIUtils.muted("No activity recorded yet."));
        }
        activityCard.body().add(activityRows, BorderLayout.CENTER);
        addCard(activityCard, 0, 3, 2, 0.3);

        content.revalidate();
        content.repaint();
    }

    private void addCard(JPanel card, int x, int y, int width, double weight) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = width;
        c.weightx = weight;
        c.weighty = 0.2;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 16, 16);
        content.add(card, c);
    }

    private JPanel statusRow(String label, int value, int total, Color color) {
        JPanel panel = new JPanel(new BorderLayout(6, 4));
        panel.setOpaque(false);
        JLabel name = new JLabel(label);
        name.setFont(Theme.font(12));
        name.setForeground(Theme.TEXT);
        JLabel count = new JLabel(String.valueOf(value));
        count.setFont(Theme.boldFont(13));
        count.setForeground(Theme.DARK);
        panel.add(name, BorderLayout.WEST);
        panel.add(count, BorderLayout.EAST);
        JPanel track = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
                g2.setColor(Theme.BORDER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                int filled = total == 0 ? 0 : (int) (getWidth() * value / total);
                g2.setColor(color);
                if (filled > 0) {
                    g2.fillRoundRect(0, 0, filled, getHeight(), 8, 8);
                }
            }
        };
        track.setPreferredSize(new Dimension(100, 8));
        track.setOpaque(false);
        panel.add(track, BorderLayout.SOUTH);
        return panel;
    }

    private Color statusColor(IncidentStatus status) {
        return switch (status) {
            case RESOLVED -> Theme.DARK;
            case IN_PROGRESS -> Theme.PRIMARY_LIGHT;
            default -> Theme.BADGE_BLUE_TEXT;
        };
    }

    private static class DonutPanel extends JPanel {
        private final Map<IncidentStatus, Integer> counts;
        private final int total;

        DonutPanel(Map<IncidentStatus, Integer> counts, int total) {
            this.counts = counts;
            this.total = total;
            setPreferredSize(new Dimension(150, 150));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
            int size = Math.min(getWidth(), getHeight()) - 20;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            int start = 90;
            for (IncidentStatus status : IncidentStatus.values()) {
                int value = counts.getOrDefault(status, 0);
                int degrees = total == 0 ? 0 : (int) Math.round(360.0 * value / total);
                g2.setColor(switch (status) {
                    case RESOLVED -> Theme.DARK;
                    case IN_PROGRESS -> Theme.PRIMARY;
                    default -> Theme.BADGE_BLUE;
                });
                g2.fillArc(x, y, size, size, start, degrees);
                start += degrees;
            }
            g2.setColor(Theme.CARD);
            int inner = size / 2;
            g2.fillOval(x + inner / 2, y + inner / 2, inner, inner);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.boldFont(20));
            String text = String.valueOf(total);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, getWidth() / 2 - fm.stringWidth(text) / 2, getHeight() / 2 + 7);
        }
    }
}
