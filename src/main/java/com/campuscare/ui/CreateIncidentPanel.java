package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.campuscare.app.ApplicationController;
import com.campuscare.components.CardPanel;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;

/** Form for reporting a new incident and choosing its notification strategy. */
public class CreateIncidentPanel extends JPanel implements RefreshablePanel {

    private final ApplicationController controller;
    private final JTextField title = new JTextField(28);
    private final JComboBox<String> category = new JComboBox<>(categoryNames());
    private final JTextField location = new JTextField(28);
    private final JTextArea description = new JTextArea(5, 28);
    private final JTextField reportedBy = new JTextField(28);
    private final JRadioButton low = new JRadioButton("Low");
    private final JRadioButton medium = new JRadioButton("Medium", true);
    private final JRadioButton high = new JRadioButton("High");
    private final JRadioButton email = new JRadioButton("Email", true);
    private final JRadioButton sms = new JRadioButton("SMS");
    private final JRadioButton inApp = new JRadioButton("In-App");
    private final JLabel counter = new JLabel("0 / 1000");

    private static String[] categoryNames() {
        IncidentCategory[] values = IncidentCategory.values();
        String[] names = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            names[i] = values[i].displayName();
        }
        return names;
    }

    public CreateIncidentPanel(ApplicationController controller) {
        super(new BorderLayout());
        this.controller = controller;
        setBackground(Theme.SURFACE);

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(Theme.SURFACE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
        JLabel heading = new JLabel("Create Incident");
        heading.setFont(Theme.titleFont());
        heading.setForeground(Theme.TEXT);
        page.add(heading);
        page.add(Box.createVerticalStrut(18));

        CardPanel card = new CardPanel("Incident details");
        JPanel form = card.body();
        form.setLayout(new GridBagLayout());
        int row = 0;
        row = addField(form, row, "Incident title *", title);
        row = addField(form, row, "Category *", category);
        row = addField(form, row, "Location *", location);

        GridBagConstraints c = constraints(row, 0);
        form.add(new JLabel("Description *"), c);
        c = constraints(row, 1);
        c.fill = GridBagConstraints.BOTH;
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        form.add(new JScrollPane(description), c);
        description.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCounter();
            }
        });
        row++;

        c = constraints(row, 1);
        JPanel counterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        counterPanel.setOpaque(false);
        counterPanel.add(counter);
        form.add(counterPanel, c);
        row++;

        row = addField(form, row, "Reported by *", reportedBy);
        row = addRadioRow(form, row, "Priority", low, medium, high);
        row = addRadioRow(form, row, "Notification method *", email, sms, inApp);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        javax.swing.JButton cancel = Theme.secondaryButton("Cancel");
        cancel.addActionListener(e -> controller.navigate("dashboard"));
        javax.swing.JButton submit = Theme.primaryButton("Create Incident");
        submit.addActionListener(e -> submit());
        buttons.add(cancel);
        buttons.add(submit);
        c = constraints(row, 1);
        form.add(buttons, c);

        page.add(card);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        // The form is intentionally user-owned; navigation does not discard entered text.
    }

    private void updateCounter() {
        int length = description.getText().length();
        counter.setText(length + " / 1000");
        counter.setForeground(length > 1000 ? Theme.BADGE_RED_TEXT : Theme.MUTED);
    }

    private void submit() {
        Incident incident = new Incident();
        incident.setTitle(title.getText());
        incident.setLocation(location.getText());
        incident.setDescription(description.getText());
        incident.setReportedBy(reportedBy.getText());
        incident.setCategory(IncidentCategory.fromDisplayName((String) category.getSelectedItem()));
        incident.setPriority(high.isSelected() ? IncidentPriority.HIGH
                : low.isSelected() ? IncidentPriority.LOW : IncidentPriority.MEDIUM);
        if (description.getText().length() > 1000) {
            JOptionPane.showMessageDialog(this, "Description must be 1000 characters or fewer.",
                    "Invalid incident", JOptionPane.ERROR_MESSAGE);
            return;
        }
        java.util.List<String> errors = incident.validate();
        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this, String.join("\n", errors), "Invalid incident",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        String method = email.isSelected() ? "Email" : sms.isSelected() ? "SMS" : "In-App";
        try {
            controller.createIncident(incident, method);
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not create incident",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        title.setText("");
        location.setText("");
        description.setText("");
        reportedBy.setText("");
        category.setSelectedIndex(0);
        medium.setSelected(true);
        email.setSelected(true);
    }

    private int addField(JPanel panel, int row, String labelText, java.awt.Component field) {
        GridBagConstraints c = constraints(row, 0);
        panel.add(new JLabel(labelText), c);
        c = constraints(row, 1);
        panel.add(field, c);
        return row + 1;
    }

    private int addRadioRow(JPanel panel, int row, String labelText, javax.swing.AbstractButton... buttons) {
        GridBagConstraints c = constraints(row, 0);
        panel.add(new JLabel(labelText), c);
        JPanel group = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        group.setOpaque(false);
        ButtonGroup toggle = new ButtonGroup();
        for (javax.swing.AbstractButton button : buttons) {
            button.setFont(Theme.font(13));
            button.setOpaque(false);
            group.add(button);
            toggle.add(button);
        }
        c = constraints(row, 1);
        panel.add(group, c);
        return row + 1;
    }

    private GridBagConstraints constraints(int row, int column) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.weightx = column == 1 ? 1 : 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 8, 6, 8);
        return c;
    }
}
