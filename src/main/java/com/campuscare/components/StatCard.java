package com.campuscare.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Compact metric card for dashboards. */
public class StatCard extends JPanel {

    public StatCard(String title, String value, String subtitle, Color accent) {
        super(new BorderLayout(6, 6));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                Theme.cardBorder(), BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(Theme.smallFont());
        titleLabel.setForeground(Theme.MUTED);
        add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.boldFont(30));
        valueLabel.setForeground(Theme.TEXT);
        add(valueLabel, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        foot.setOpaque(false);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.smallFont());
        subtitleLabel.setForeground(accent);
        foot.add(subtitleLabel);
        add(foot, BorderLayout.SOUTH);
    }
}
