package ui;

import model.Vehicle;
import model.VehicleType;
import service.VehicleService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleAdministrationPanel extends JPanel {
    private final VehicleService vehicleService;

    private final JTextField idField = new JTextField(12);
    private final JTextField brandField = new JTextField(12);
    private final JTextField modelField = new JTextField(12);
    private final JTextField yearField = new JTextField(12);
    private final JTextField priceField = new JTextField(12);
    private final JComboBox<VehicleType> typeCombo = new JComboBox<>();
    private final JTextField searchField = new JTextField(15);

    private final DefaultTableModel tableModel;
    private final JTable vehiclesTable;

    public VehicleAdministrationPanel(VehicleService vehicleService) {
        this.vehicleService = vehicleService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 6, 6));
        formPanel.add(new JLabel("Vehicle ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Brand:"));
        formPanel.add(brandField);
        formPanel.add(new JLabel("Model:"));
        formPanel.add(modelField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Daily Price:"));
        formPanel.add(priceField);
        formPanel.add(new JLabel("Vehicle Type:"));
        formPanel.add(typeCombo);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Show All / Refresh");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (ID, Brand, Model):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonsPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = { "ID", "Brand", "Model", "Year", "Daily Price", "Type", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehiclesTable = new JTable(tableModel);
        vehiclesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(vehiclesTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> saveVehicle(false));
        updateButton.addActionListener(e -> saveVehicle(true));
        deleteButton.addActionListener(e -> handleDelete());
        clearButton.addActionListener(e -> clearFields());
        searchButton.addActionListener(e -> {
            clearFields();
            populateTable(vehicleService.searchVehicles(searchField.getText().trim()));
        });
        refreshButton.addActionListener(e -> refreshData());
        vehiclesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectVehicle();
            }
        });

        refreshData();
    }

    private void saveVehicle(boolean update) {
        try {
            if (update && vehiclesTable.getSelectedRow() == -1) {
                throw new IllegalArgumentException("Select a vehicle first.");
            }
            if (!update && !idField.isEditable()) {
                throw new IllegalArgumentException("Click Clear before adding a new vehicle.");
            }

            Vehicle vehicle = new Vehicle(
                    idField.getText().trim(),
                    brandField.getText().trim(),
                    modelField.getText().trim(),
                    Integer.parseInt(yearField.getText().trim()),
                    Double.parseDouble(priceField.getText().trim()),
                    (VehicleType) typeCombo.getSelectedItem());

            if (update) {
                vehicleService.updateVehicle(vehicle);
            } else {
                vehicleService.addVehicle(vehicle);
            }
            refreshData();
            JOptionPane.showMessageDialog(this, update ? "Vehicle updated." : "Vehicle added.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid year and price.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (vehiclesTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Select a vehicle first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this vehicle?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                vehicleService.deleteVehicle(idField.getText());
                refreshData();
                JOptionPane.showMessageDialog(this, "Vehicle deleted.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void selectVehicle() {
        int row = vehiclesTable.getSelectedRow();
        if (row == -1)
            return;
        idField.setText(tableModel.getValueAt(row, 0).toString());
        idField.setEditable(false);
        brandField.setText(tableModel.getValueAt(row, 1).toString());
        modelField.setText(tableModel.getValueAt(row, 2).toString());
        yearField.setText(tableModel.getValueAt(row, 3).toString());
        priceField.setText(tableModel.getValueAt(row, 4).toString());
        typeCombo.setSelectedItem(tableModel.getValueAt(row, 5));
    }

    private void clearFields() {
        vehiclesTable.clearSelection();
        idField.setText("");
        idField.setEditable(true);
        brandField.setText("");
        modelField.setText("");
        yearField.setText("");
        priceField.setText("");
        if (typeCombo.getItemCount() > 0)
            typeCombo.setSelectedIndex(0);
    }

    private void populateTable(List<Vehicle> vehicles) {
        tableModel.setRowCount(0);
        for (Vehicle v : vehicles) {
            tableModel.addRow(new Object[] { v.getId(), v.getBrand(), v.getModel(),
                    v.getYear(), v.getDailyPrice(), v.getVehicleType(), v.getVehicleStatus() });
        }
    }

    public void refreshData() {
        typeCombo.removeAllItems();
        for (VehicleType t : vehicleService.getAllTypes()) {
            typeCombo.addItem(t);
        }
        searchField.setText("");
        clearFields();
        populateTable(vehicleService.getAllVehicles());
    }
}
