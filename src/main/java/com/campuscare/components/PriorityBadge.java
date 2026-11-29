package com.campuscare.components;

import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.campuscare.model.IncidentPriority;

/** Soft colored priority pill. */
public class PriorityBadge extends JPanel {

    public PriorityBadge(IncidentPriority priority) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        Color background;
        Color foreground;
        if (priority == IncidentPriority.HIGH) {
            background = Theme.BADGE_RED;
            foreground = Theme.BADGE_RED_TEXT;
        } else if (priority == IncidentPriority.MEDIUM) {
            background = Theme.BADGE_ORANGE;
            foreground = Theme.BADGE_ORANGE_TEXT;
        } else {
            background = Theme.BADGE_GREEN;
            foreground = Theme.BADGE_GREEN_TEXT;
        }
        setBackground(background);
        setBorder(BorderFactory.createCompoundBorder(
                Theme.pill(background), BorderFactory.createEmptyBorder(1, 10, 1, 10)));
        JLabel label = new JLabel(priority.displayName());
        label.setFont(Theme.boldFont(11));
        label.setForeground(foreground);
        add(label);
    }
}
