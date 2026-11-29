package com.campuscare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
import com.campuscare.components.StatCard;
import com.campuscare.components.Theme;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;
import com.campuscare.model.IncidentStatus;
import com.campuscare.util.UIUtils;

/** Incidents screen: metrics, search/filters, table and CRUD actions. */
public class IncidentManagementPanel extends JPanel implements RefreshablePanel {

    private static final String[] COLUMNS = {
            "Incident ID", "Title", "Category", "Location", "Priority", "Status", "Date Reported", "Actions"
    };

    private final ApplicationController controller;
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
    private final JTextField search = new JTextField(22);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JComboBox<String> priorityFilter = new JComboBox<>();
    private final JComboBox<String> statusFilter = new JComboBox<>();

    public IncidentManagementPanel(ApplicationController controller) {
        super(new BorderLayout(12, 12));
        this.controller = controller;
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JLabel title = new JLabel("Incident Management");
        title.setFont(Theme.titleFont());
        title.setForeground(Theme.TEXT);

        stats.setOpaque(false);
        stats.add(new StatCard("Total incidents", "0", "All reported", Theme.DARK));
        stats.add(new StatCard("Reported", "0", "Awaiting action", Theme.BADGE_BLUE_TEXT));
        stats.add(new StatCard("In progress", "0", "Being handled", Theme.BADGE_ORANGE_TEXT));
        stats.add(new StatCard("Resolved", "0", "Completed", Theme.PRIMARY));
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setOpaque(false);
        filters.add(UIUtils.muted("Search"));
        filters.add(search);
        categoryFilter.addItem("All");
        for (IncidentCategory value : IncidentCategory.values()) {
            categoryFilter.addItem(value.displayName());
        }
        priorityFilter.addItem("All");
        for (IncidentPriority value : IncidentPriority.values()) {
            priorityFilter.addItem(value.displayName());
        }
        statusFilter.addItem("All");
        for (IncidentStatus value : IncidentStatus.values()) {
            statusFilter.addItem(value.displayName());
        }
        filters.add(categoryFilter);
        filters.add(priorityFilter);
        filters.add(statusFilter);
        JButton clear = Theme.secondaryButton("Clear filters");
        clear.addActionListener(e -> {
            search.setText("");
            categoryFilter.setSelectedIndex(0);
            priorityFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
        });
        filters.add(clear);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(filters, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        table.setRowHeight(34);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelected();
                }
            }
        });
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton view = Theme.secondaryButton("View");
        view.addActionListener(e -> viewSelected());
        JButton edit = Theme.secondaryButton("Edit");
        edit.addActionListener(e -> editSelected());
        JButton delete = Theme.secondaryButton("Delete");
        delete.addActionListener(e -> deleteSelected());
        JButton export = Theme.primaryButton("Export CSV");
        export.addActionListener(e -> exportCsv());
        actions.add(view);
        actions.add(edit);
        actions.add(delete);
        actions.add(export);
        add(actions, BorderLayout.SOUTH);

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
        for (JComboBox<String> box : List.of(categoryFilter, priorityFilter, statusFilter)) {
            box.addActionListener(e -> loadRows());
        }
        refresh();
    }

    @Override
    public void refresh() {
        List<Incident> all = controller.incidentService().findAll();
        setStatValue((StatCard) stats.getComponent(0), all.size());
        int index = 1;
        for (IncidentStatus status : IncidentStatus.values()) {
            int count = (int) all.stream().filter(i -> i.getStatus() == status).count();
            setStatValue((StatCard) stats.getComponent(index++), count);
        }
        loadRows();
    }

    private void setStatValue(StatCard card, int value) {
        for (java.awt.Component component : card.getComponents()) {
            if (component instanceof JLabel label && label.getFont().getSize() == 30) {
                label.setText(String.valueOf(value));
                return;
            }
        }
        throw new IllegalStateException("Stat card value label missing");
    }

    private void loadRows() {
        model.setRowCount(0);
        List<Incident> incidents = controller.incidentService().search(
                search.getText(),
                selected(categoryFilter),
                selected(priorityFilter),
                selected(statusFilter));
        for (Incident incident : incidents) {
            model.addRow(new Object[] {
                    incident.getId(), incident.getTitle(), incident.getCategory().displayName(),
                    incident.getLocation(), incident.getPriority().displayName(),
                    incident.getStatus().displayName(), incident.getReportedAt(),
                    "View · Edit · Delete"
            });
        }
    }

    private String selected(JComboBox<String> box) {
        Object value = box.getSelectedItem();
        return value == null || "All".equals(value) ? "" : value.toString();
    }

    private Incident selectedIncident() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an incident first.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return controller.incidentRepository().findById((String) model.getValueAt(row, 0)).orElse(null);
    }

    private void viewSelected() {
        Incident incident = selectedIncident();
        if (incident != null) {
            controller.openIncidentDetails(incident.getId());
        }
    }

    private void editSelected() {
        Incident incident = selectedIncident();
        if (incident == null) {
            return;
        }
        IncidentFormDialog dialog = new IncidentFormDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this), incident);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            controller.incidentService().update(incident);
            controller.refreshAll();
            controller.frame().message("Incident " + incident.getId() + " updated.");
        }
    }

    private void deleteSelected() {
        Incident incident = selectedIncident();
        if (incident == null) {
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Delete " + incident.getId() + " — " + incident.getTitle() + "? This cannot be undone.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            controller.deleteIncident(incident.getId());
        }
    }

    private void exportCsv() {
        StringBuilder csv = new StringBuilder("Incident ID,Title,Category,Location,Priority,Status,Date Reported\n");
        for (Incident incident : controller.incidentService().findAll()) {
            csv.append(cell(incident.getId())).append(',').append(cell(incident.getTitle())).append(',')
                    .append(cell(incident.getCategory().displayName())).append(',')
                    .append(cell(incident.getLocation())).append(',')
                    .append(cell(incident.getPriority().displayName())).append(',')
                    .append(cell(incident.getStatus().displayName())).append(',')
                    .append(cell(incident.getReportedAt())).append('\n');
        }
        try {
            Files.writeString(Path.of("incidents.csv"), csv.toString(), StandardCharsets.UTF_8);
            controller.frame().message("Exported incidents.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not write incidents.csv: " + e.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String cell(String value) {
        return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\"";
    }
}
