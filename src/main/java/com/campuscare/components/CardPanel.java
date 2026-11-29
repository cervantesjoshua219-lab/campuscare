package com.campuscare.components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** White rounded card used throughout the app. */
public class CardPanel extends JPanel {

    private final JPanel body = new JPanel(new BorderLayout(10, 10));

    public CardPanel() {
        this(null);
    }

    public CardPanel(String title) {
        super(new BorderLayout(12, 12));
        setOpaque(true);
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                Theme.cardBorder(), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        body.setOpaque(false);
        if (title != null && !title.isBlank()) {
            JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            heading.setOpaque(false);
            JLabel label = new JLabel(title);
            label.setFont(Theme.boldFont(15));
            label.setForeground(Theme.TEXT);
            heading.add(label);
            add(heading, BorderLayout.NORTH);
        }
        add(body, BorderLayout.CENTER);
    }

    public JPanel body() {
        return body;
    }
}
