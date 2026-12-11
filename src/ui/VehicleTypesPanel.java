package ui;

import model.VehicleType;
import service.VehicleService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VehicleTypesPanel extends JPanel {
    private final VehicleService vehicleService;
    private final JTextField idField = new JTextField(12);
    private final JTextField nameField = new JTextField(12);
    private final DefaultTableModel tableModel;
    private final JTable typesTable;

    public VehicleTypesPanel(VehicleService vehicleService) {
        this.vehicleService = vehicleService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        formPanel.add(new JLabel("Type ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Type Name:"));
        formPanel.add(nameField);

        JButton addButton = new JButton("Add Type");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        String[] columns = { "Type ID", "Type Name" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        typesTable = new JTable(tableModel);
        typesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(typesTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> saveType(false));
        updateButton.addActionListener(e -> saveType(true));
        deleteButton.addActionListener(e -> handleDelete());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshData());
        typesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                selectType();
        });

        refreshData();
    }

    private void saveType(boolean update) {
        try {
            if (update && typesTable.getSelectedRow() == -1) {
                throw new IllegalArgumentException("Select a type first.");
            }
            if (!update && !idField.isEditable()) {
                throw new IllegalArgumentException("Click Clear before adding a new type.");
            }
            VehicleType type = new VehicleType(idField.getText().trim(), nameField.getText().trim());
            if (update) {
                vehicleService.updateVehicleType(type);
            } else {
                vehicleService.addVehicleType(type);
            }
            refreshData();
            JOptionPane.showMessageDialog(this, update ? "Type updated." : "Type added.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (typesTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Select a type first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this type?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                vehicleService.deleteVehicleType(idField.getText());
                refreshData();
                JOptionPane.showMessageDialog(this, "Type deleted.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void selectType() {
        int row = typesTable.getSelectedRow();
        if (row == -1)
            return;
        idField.setText(tableModel.getValueAt(row, 0).toString());
        idField.setEditable(false);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
    }

    private void clearFields() {
        typesTable.clearSelection();
        idField.setText("");
        idField.setEditable(true);
        nameField.setText("");
    }

    public void refreshData() {
        clearFields();
        tableModel.setRowCount(0);
        for (VehicleType t : vehicleService.getAllTypes()) {
            tableModel.addRow(new Object[] { t.getTypeId(), t.getTypeName() });
        }
        ;
    }
}
