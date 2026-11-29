package com.campuscare;

import javax.swing.SwingUtilities;

import com.campuscare.app.ApplicationController;

/** Entry point for the CampusCare desktop application. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ApplicationController().start());
    }
}
