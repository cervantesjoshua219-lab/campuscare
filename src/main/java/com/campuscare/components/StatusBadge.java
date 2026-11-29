package com.campuscare.components;

import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.campuscare.model.IncidentStatus;

/** Soft colored status pill. */
public class StatusBadge extends JPanel {

    public StatusBadge(IncidentStatus status) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        Color background;
        Color foreground;
        if (status == IncidentStatus.RESOLVED) {
            background = Theme.BADGE_GREEN;
            foreground = Theme.BADGE_GREEN_TEXT;
        } else if (status == IncidentStatus.IN_PROGRESS) {
            background = Theme.BADGE_ORANGE;
            foreground = Theme.BADGE_ORANGE_TEXT;
        } else {
            background = Theme.BADGE_BLUE;
            foreground = Theme.BADGE_BLUE_TEXT;
        }
        setBackground(background);
        setBorder(BorderFactory.createCompoundBorder(
                Theme.pill(background), BorderFactory.createEmptyBorder(1, 10, 1, 10)));
        JLabel label = new JLabel(status.displayName());
        label.setFont(Theme.boldFont(11));
        label.setForeground(foreground);
        add(label);
    }
}
