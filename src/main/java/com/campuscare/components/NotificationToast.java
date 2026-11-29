package com.campuscare.components;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Footer message strip used for brief confirmations. */
public class NotificationToast extends JPanel {

    private final JLabel message = new JLabel("Ready");

    public NotificationToast() {
        super(new BorderLayout());
        setBackground(Theme.OUTER);
        setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        message.setFont(Theme.smallFont());
        message.setForeground(Theme.DARK);
        add(message, BorderLayout.WEST);
    }

    public void showMessage(String text) {
        message.setText(text);
        setBackground(text.startsWith("Error") ? new Color(0xFFE3E3) : Theme.OUTER);
        repaint();
    }
}
