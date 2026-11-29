package com.campuscare.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Top navigation bar from the Figma design. */
public class HeaderPanel extends JPanel {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeKey = "dashboard";

    public HeaderPanel(Consumer<String> navigator) {
        super(new BorderLayout(12, 0));
        setBackground(Theme.CARD);
        setPreferredSize(new Dimension(1440, 72));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("CC");
        mark.setOpaque(true);
        mark.setBackground(Theme.DARK);
        mark.setForeground(Theme.PRIMARY);
        mark.setFont(Theme.boldFont(16));
        mark.setHorizontalAlignment(JLabel.CENTER);
        mark.setBorder(Theme.pill(Theme.DARK));
        mark.setPreferredSize(new Dimension(40, 40));
        brand.add(mark);
        JLabel name = new JLabel("CampusCare");
        name.setFont(Theme.boldFont(18));
        name.setForeground(Theme.DARK);
        brand.add(name);
        add(brand, BorderLayout.WEST);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        nav.setOpaque(false);
        addNav(nav, navigator, "dashboard", "Overview");
        addNav(nav, navigator, "incidents", "Incidents");
        addNav(nav, navigator, "create", "Create Incident");
        addNav(nav, navigator, "notifications", "Notifications");
        addNav(nav, navigator, "subscribers", "Subscribers");
        addNav(nav, navigator, "observer", "Observer Demo");
        addNav(nav, navigator, "settings", "Settings");
        add(nav, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton search = new JButton("Search incidents");
        search.setFont(Theme.font(12));
        search.setForeground(Theme.MUTED);
        search.setBackground(Theme.SURFACE);
        search.setBorder(Theme.pill(Theme.SURFACE));
        search.setFocusPainted(false);
        search.addActionListener(e -> navigator.accept("incidents"));
        JButton bell = new JButton("Notifications");
        bell.setFont(Theme.font(12));
        bell.setForeground(Theme.DARK);
        bell.setBackground(Theme.PRIMARY_LIGHT);
        bell.setBorder(Theme.pill(Theme.PRIMARY_LIGHT));
        bell.setFocusPainted(false);
        bell.addActionListener(e -> navigator.accept("notifications"));
        JLabel admin = new JLabel("Admin");
        admin.setFont(Theme.boldFont(12));
        admin.setForeground(Theme.TEXT);
        actions.add(search);
        actions.add(bell);
        actions.add(admin);
        add(actions, BorderLayout.EAST);

        setActive(activeKey);
    }

    private void addNav(JPanel nav, Consumer<String> navigator, String key, String label) {
        JButton button = new JButton(label);
        button.setFont(Theme.font(12));
        button.setFocusPainted(false);
        button.addActionListener(e -> navigator.accept(key));
        navButtons.put(key, button);
        nav.add(button);
    }

    public void setActive(String key) {
        activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean active = entry.getKey().equals(activeKey);
            Color background = active ? Theme.PRIMARY : Theme.CARD;
            button.setBackground(background);
            button.setForeground(Theme.DARK);
            button.setBorder(Theme.pill(background));
            button.setOpaque(true);
        }
    }

    public String activeKey() {
        return activeKey;
    }
}
