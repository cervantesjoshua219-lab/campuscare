package com.campuscare.util;

import javax.swing.JLabel;

import com.campuscare.components.Theme;

/** Small Swing label helpers used across screens. */
public final class UIUtils {

    private UIUtils() {
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.boldFont(18));
        label.setForeground(Theme.TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(12));
        label.setForeground(Theme.MUTED);
        return label;
    }
}
