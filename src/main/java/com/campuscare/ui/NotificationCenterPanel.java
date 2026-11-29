package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.Theme;
import com.campuscare.model.NotificationRecord;
import com.campuscare.util.UIUtils;

/** Notification history with text, method and delivery-status filters. */
public class NotificationCenterPanel extends JPanel implements RefreshablePanel {

    private static final String[] COLUMNS = {
            "ID", "Incident", "Title", "Method", "Recipient", "Message", "Created", "Delivery", "Read"
    };

    private final ApplicationController controller;
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(22);
    private final JComboBox<String> method = new JComboBox<>(new String[] { "All", "Email", "SMS", "In-App" });
    private final JComboBox<String> status = new JComboBox<>(new String[] { "All", "Simulated", "Sent", "Delivered" });

    public NotificationCenterPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JLabel title = new JLabel("Notification Center");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setOpaque(false);
        filters.add(UIUtils.muted("Search"));
        filters.add(search);
        filters.add(method);
        filters.add(status);
        JButton markRead = Theme.primaryButton("Mark all as read");
        markRead.addActionListener(e -> {
            controller.notificationHistoryService().markAllRead();
            controller.refreshAll();
            controller.frame().message("All notifications marked as read.");
        });
        filters.add(markRead);
        top.add(filters, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        table.setRowHeight(32);
        add(scroll, BorderLayout.CENTER);

        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadRows();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadRows();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadRows();
            }
        };
        search.getDocument().addDocumentListener(listener);
        method.addActionListener(e -> loadRows());
        status.addActionListener(e -> loadRows());
        refresh();
    }

    @Override
    public void refresh() {
        loadRows();
    }

    private void loadRows() {
        model.setRowCount(0);
        for (NotificationRecord record : controller.notificationHistoryService().search(
                search.getText(), (String) method.getSelectedItem(), (String) status.getSelectedItem())) {
            model.addRow(new Object[] {
                    record.getId(), record.getIncidentId(), record.getIncidentTitle(), record.getMethod(),
                    record.getRecipient(), record.getMessage(), record.getCreatedAt(),
                    record.getDeliveryStatus(), record.isRead() ? "Yes" : "No"
            });
        }
    }
}
