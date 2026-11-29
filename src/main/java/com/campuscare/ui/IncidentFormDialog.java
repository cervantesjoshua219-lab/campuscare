package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;

/** Modal form used for both editing an incident and viewing its details. */
public class IncidentFormDialog extends JDialog {

    private final JTextField title = new JTextField(24);
    private final JComboBox<String> category = new JComboBox<>(names(IncidentCategory.values()));
    private final JTextField location = new JTextField(24);
    private final JTextArea description = new JTextArea(4, 24);
    private final JComboBox<String> priority = new JComboBox<>(names(IncidentPriority.values()));
    private final JTextField reportedBy = new JTextField(24);
    private final JComboBox<String> method = new JComboBox<>(new String[] { "Email", "SMS", "In-App" });
    private boolean saved;

    private static String[] names(Enum<?>[] values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i].toString();
        }
        return result;
    }

    public IncidentFormDialog(Window parent, Incident incident) {
        super(parent, "Edit incident " + incident.getId(), ModalityType.APPLICATION_MODAL);
        setBackground(Theme.SURFACE);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 18, 22));
        form.setBackground(Theme.CARD);

        int row = 0;
        row = addField(form, row, "Title", title);
        row = addField(form, row, "Category", category);
        row = addField(form, row, "Location", location);
        row = addField(form, row, "Priority", priority);
        row = addField(form, row, "Reported by", reportedBy);
        row = addField(form, row, "Notification method", method);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(6, 0, 0, 0);
        form.add(new JLabel("Description"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        form.add(new JScrollPane(description), c);

        title.setText(incident.getTitle());
        location.setText(incident.getLocation());
        description.setText(incident.getDescription());
        reportedBy.setText(incident.getReportedBy());
        category.setSelectedItem(incident.getCategory().displayName());
        priority.setSelectedItem(incident.getPriority().displayName());
        method.setSelectedItem(incident.getNotificationMethod());

        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton save = Theme.primaryButton("Save changes");
        save.addActionListener(e -> {
            if (applyTo(incident)) {
                saved = true;
                dispose();
            }
        });
        JButton cancel = Theme.secondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout(10, 10));
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private int addField(JPanel panel, int row, String label, java.awt.Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 0, 0, 0);
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
        return row + 1;
    }

    private boolean applyTo(Incident incident) {
        incident.setTitle(title.getText());
        incident.setLocation(location.getText());
        incident.setDescription(description.getText());
        incident.setReportedBy(reportedBy.getText());
        incident.setCategory(IncidentCategory.fromDisplayName((String) category.getSelectedItem()));
        incident.setPriority(IncidentPriority.fromDisplayName((String) priority.getSelectedItem()));
        incident.setNotificationMethod((String) method.getSelectedItem());
        List<String> errors = incident.validate();
        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this, String.join("\n", errors), "Invalid incident",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public boolean isSaved() {
        return saved;
    }
}
