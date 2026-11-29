package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.Subscriber;
import com.campuscare.util.IDGenerator;
import com.campuscare.util.UIUtils;

/** Subscriber CRUD and per-incident subscription controls. */
public class SubscriberManagementPanel extends JPanel implements RefreshablePanel {

    private static final String[] COLUMNS = { "ID", "Name", "Role", "Email", "Phone", "Department" };
    private final ApplicationController controller;
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> incidentBox = new JComboBox<>();

    public SubscriberManagementPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JLabel title = new JLabel("Subscribers & Observers");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        table.setRowHeight(34);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton add = Theme.primaryButton("Add subscriber");
        add.addActionListener(e -> openForm(null));
        JButton edit = Theme.secondaryButton("Edit");
        edit.addActionListener(e -> openForm(selected()));
        JButton remove = Theme.secondaryButton("Remove");
        remove.addActionListener(e -> removeSelected());
        actions.add(UIUtils.muted("Incident:"));
        actions.add(incidentBox);
        JButton subscribe = Theme.secondaryButton("Subscribe");
        subscribe.addActionListener(e -> changeSubscription(true));
        JButton unsubscribe = Theme.secondaryButton("Unsubscribe");
        unsubscribe.addActionListener(e -> changeSubscription(false));
        actions.add(subscribe);
        actions.add(unsubscribe);
        actions.add(edit);
        actions.add(remove);
        actions.add(add);
        add(actions, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Subscriber subscriber : controller.subscriberService().findAll()) {
            model.addRow(new Object[] { subscriber.getId(), subscriber.getName(), subscriber.getRole(),
                    subscriber.getEmail(), subscriber.getPhone(), subscriber.getDepartment() });
        }
        String selected = (String) incidentBox.getSelectedItem();
        incidentBox.removeAllItems();
        for (Incident incident : controller.incidentService().findAll()) {
            incidentBox.addItem(incident.getId() + " — " + incident.getTitle());
        }
        if (selected != null) {
            incidentBox.setSelectedItem(selected);
        }
    }

    private Subscriber selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a subscriber first.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        String id = (String) model.getValueAt(row, 0);
        return controller.subscriberService().findById(id).orElse(null);
    }

    private void openForm(Subscriber subscriber) {
        SubscriberFormDialog dialog = new SubscriberFormDialog(
                SwingUtilities.getWindowAncestor(this), subscriber,
                IDGenerator.nextSubscriberId(controller.subscriberService().findAll().stream()
                        .map(Subscriber::getId).toList()));
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            controller.subscriberService().save(dialog.subscriber());
            controller.refreshAll();
            controller.frame().message("Subscriber saved.");
        }
    }

    private void removeSelected() {
        Subscriber subscriber = selected();
        if (subscriber == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove " + subscriber.getName() + " and all of their subscriptions?",
                "Confirm removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            controller.subscriberService().delete(subscriber.getId());
            controller.refreshAll();
        }
    }

    private void changeSubscription(boolean subscribe) {
        Subscriber subscriber = selected();
        if (subscriber == null || incidentBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Select an incident and a subscriber.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String incidentId = ((String) incidentBox.getSelectedItem()).split(" — ", 2)[0];
        Incident incident = controller.incidentService().findById(incidentId);
        if (subscribe) {
            controller.incidentService().subscribe(incident, subscriber);
        } else {
            controller.incidentService().unsubscribe(incident, subscriber);
        }
        controller.refreshAll();
        controller.frame().message((subscribe ? "Subscribed " : "Unsubscribed ") + subscriber.getName());
    }

    private static class SubscriberFormDialog extends JDialog {
        private final JTextField id = new JTextField(20);
        private final JTextField name = new JTextField(20);
        private final JComboBox<String> role = new JComboBox<>(new String[] {
                "Laboratory Technician", "IT Support Staff", "Department Coordinator",
                "Campus Security", "Maintenance Staff" });
        private final JTextField email = new JTextField(20);
        private final JTextField phone = new JTextField(20);
        private final JTextField department = new JTextField(20);
        private final Subscriber subscriber;
        private boolean saved;

        SubscriberFormDialog(java.awt.Window parent, Subscriber existing, String suggestedId) {
            super(parent, existing == null ? "Add subscriber" : "Edit subscriber",
                    ModalityType.APPLICATION_MODAL);
            role.setEditable(true);
            subscriber = existing == null ? new Subscriber() : existing;
            id.setText(existing == null ? suggestedId : existing.getId());
            id.setEditable(existing == null);
            if (existing != null) {
                name.setText(existing.getName());
                role.setSelectedItem(existing.getRole());
                email.setText(existing.getEmail());
                phone.setText(existing.getPhone());
                department.setText(existing.getDepartment());
            }

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
            int row = 0;
            row = field(form, row, "Subscriber ID", id);
            row = field(form, row, "Name", name);
            row = field(form, row, "Role", role);
            row = field(form, row, "Email", email);
            row = field(form, row, "Phone", phone);
            row = field(form, row, "Department", department);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            JButton cancel = Theme.secondaryButton("Cancel");
            cancel.addActionListener(e -> dispose());
            JButton save = Theme.primaryButton("Save");
            save.addActionListener(e -> {
                if (apply()) {
                    saved = true;
                    dispose();
                }
            });
            buttons.add(cancel);
            buttons.add(save);

            setLayout(new BorderLayout(10, 10));
            add(form, BorderLayout.CENTER);
            add(buttons, BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(parent);
        }

        private int field(JPanel panel, int row, String label, java.awt.Component component) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(5, 0, 5, 0);
            panel.add(new JLabel(label), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(component, c);
            return row + 1;
        }

        private boolean apply() {
            if (id.getText().isBlank() || name.getText().isBlank()
                    || String.valueOf(role.getSelectedItem()).isBlank()) {
                JOptionPane.showMessageDialog(this, "ID, name and role are required.", "Invalid subscriber",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
            subscriber.setId(id.getText().trim());
            subscriber.setName(name.getText().trim());
            subscriber.setRole(String.valueOf(role.getSelectedItem()).trim());
            subscriber.setEmail(email.getText().trim());
            subscriber.setPhone(phone.getText().trim());
            subscriber.setDepartment(department.getText().trim());
            return true;
        }

        boolean isSaved() {
            return saved;
        }

        Subscriber subscriber() {
            return subscriber;
        }
    }
}
