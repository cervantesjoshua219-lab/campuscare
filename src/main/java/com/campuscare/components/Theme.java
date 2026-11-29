package com.campuscare.components;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;

/** Shared Figma-derived palette and typography. */
public final class Theme {

    public static final Color OUTER = new Color(0xDCDCDC);
    public static final Color SURFACE = new Color(0xF8F8F8);
    public static final Color CARD = Color.WHITE;
    public static final Color PRIMARY = new Color(0xA8EF68);
    public static final Color PRIMARY_LIGHT = new Color(0xC4F58D);
    public static final Color PRIMARY_ALT = new Color(0xBDF58C);
    public static final Color DARK = new Color(0x174B20);
    public static final Color TEXT = new Color(0x161616);
    public static final Color MUTED = new Color(0x707070);
    public static final Color BORDER = new Color(0xEAEAEA);
    public static final Color BADGE_RED = new Color(0xFFE3E3);
    public static final Color BADGE_RED_TEXT = new Color(0xB42323);
    public static final Color BADGE_ORANGE = new Color(0xFFF0D6);
    public static final Color BADGE_ORANGE_TEXT = new Color(0x9A5B00);
    public static final Color BADGE_GREEN = new Color(0xE1F6D5);
    public static final Color BADGE_GREEN_TEXT = DARK;
    public static final Color BADGE_BLUE = new Color(0xE4F0FF);
    public static final Color BADGE_BLUE_TEXT = new Color(0x245A9B);

    private Theme() {
    }

    private static String family() {
        return "Segoe UI";
    }

    public static Font font(int size) {
        return new Font(family(), Font.PLAIN, size);
    }

    public static Font boldFont(int size) {
        return new Font(family(), Font.BOLD, size);
    }

    public static Font titleFont() {
        return boldFont(28);
    }

    public static Font smallFont() {
        return font(12);
    }

    public static Border cardBorder() {
        return BorderFactory.createLineBorder(BORDER, 1, true);
    }

    public static Border pill(Color background) {
        return BorderFactory.createLineBorder(background, 14, true);
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(boldFont(13));
        button.setForeground(DARK);
        button.setBackground(PRIMARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 14, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(font(13));
        button.setForeground(TEXT);
        button.setBackground(CARD);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 12, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        button.setFocusPainted(false);
        button.setOpaque(true);
        return button;
    }
}
