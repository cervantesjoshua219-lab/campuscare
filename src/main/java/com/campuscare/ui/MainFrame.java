package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

import com.campuscare.components.HeaderPanel;
import com.campuscare.components.NotificationToast;
import com.campuscare.components.Theme;

/** Application window: fixed top bar, CardLayout content, status footer. */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final HeaderPanel header;
    private final NotificationToast toast = new NotificationToast();

    public MainFrame(Consumer<String> navigator) {
        super("CampusCare — Campus Incident Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.SURFACE);

        header = new HeaderPanel(navigator);
        add(header, BorderLayout.NORTH);

        content.setBackground(Theme.SURFACE);
        add(content, BorderLayout.CENTER);
        add(toast, BorderLayout.SOUTH);

        setSize(1440, 900);
        setMinimumSize(new Dimension(1280, 800));
        setLocationRelativeTo(null);
    }

    public void addScreen(String key, JComponent panel) {
        content.add(panel, key);
    }

    public void show(String key) {
        cards.show(content, key);
        header.setActive(key);
        refreshCurrent();
    }

    public void refreshCurrent() {
        for (java.awt.Component component : content.getComponents()) {
            if (component.isVisible() && component instanceof RefreshablePanel refreshable) {
                refreshable.refresh();
            }
        }
    }

    public void refreshAll() {
        for (java.awt.Component component : content.getComponents()) {
            if (component instanceof RefreshablePanel refreshable) {
                refreshable.refresh();
            }
        }
    }

    public void message(String text) {
        toast.showMessage(text);
    }
}
