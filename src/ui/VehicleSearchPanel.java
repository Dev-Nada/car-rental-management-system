package ui;

import model.User;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import repository.VehicleRepository;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleSearchPanel extends JPanel {
    private final VehicleRepository vehicleRepository;
    private final VehicleSearchService searchService;
    private final VehicleAvailabilityService availabilityService;
    private final User currentUser;

    private final JTextField brandField = new JTextField(12);
    private final JComboBox<Object> typeCombo = new JComboBox<>();
    private final JTextField maxPriceField = new JTextField(8);
    private final JButton searchButton = new JButton("Search");
    private final JButton resetButton = new JButton("Reset");

    private final DefaultTableModel tableModel;
    private final JTable resultsTable;
    private final JLabel statusMessageLabel = new JLabel(" ");

    private final JComboBox<VehicleStatus> newStatusCombo = new JComboBox<>(
            new VehicleStatus[] { VehicleStatus.Available, VehicleStatus.Maintenance });
    private final JButton updateStatusButton = new JButton("Update Status");

    public VehicleSearchPanel(VehicleRepository vehicleRepository,
            VehicleSearchService searchService,
            VehicleAvailabilityService availabilityService,
            AuthorizationService authorizationService,
            User currentUser) {
        this.vehicleRepository = vehicleRepository;
        this.searchService = searchService;
        this.availabilityService = availabilityService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filterPanel.add(new JLabel("Brand:"));
        filterPanel.add(brandField);

        filterPanel.add(new JLabel("Type:"));
        loadTypesIntoCombo();
        filterPanel.add(typeCombo);

        filterPanel.add(new JLabel("Max Daily Price:"));
        filterPanel.add(maxPriceField);

        filterPanel.add(searchButton);
        filterPanel.add(resetButton);

        String[] columns = { "ID", "Brand", "Model", "Year", "Daily Price", "Type", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        statusMessageLabel.setForeground(new Color(180, 0, 0));
        centerPanel.add(statusMessageLabel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        boolean canUpdate = authorizationService != null && authorizationService.canUpdateVehicleStatus(currentUser);
        bottomPanel.add(new JLabel("Update Selected Status:"));
        bottomPanel.add(newStatusCombo);
        bottomPanel.add(updateStatusButton);
        newStatusCombo.setEnabled(canUpdate);
        updateStatusButton.setEnabled(canUpdate);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(filterPanel, BorderLayout.CENTER);
        topContainer.add(bottomPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        searchButton.addActionListener(e -> performSearch());
        resetButton.addActionListener(e -> resetFilters());
        updateStatusButton.addActionListener(e -> performStatusUpdate());

        populateTable(searchService.getAllVehicles());
    }

    public void refreshData() {
        resetFilters();
    }

    private void loadTypesIntoCombo() {
        typeCombo.removeAllItems();
        typeCombo.addItem("All Types");
        if (vehicleRepository != null) {
            for (VehicleType t : vehicleRepository.getAllTypes()) {
                typeCombo.addItem(t);
            }
        }
    }

    private void performSearch() {
        String brand = brandField.getText();

        VehicleType selectedType = null;
        Object chosenType = typeCombo.getSelectedItem();
        if (chosenType instanceof VehicleType) {
            selectedType = (VehicleType) chosenType;
        }

        Double maxPrice = null;
        String priceText = maxPriceField.getText().trim();
        if (!priceText.isEmpty()) {
            try {
                maxPrice = Double.parseDouble(priceText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid number for Max Daily Price.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            List<Vehicle> results = searchService.searchVehicles(brand, selectedType, maxPrice);
            populateTable(results);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Search Error",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetFilters() {
        brandField.setText("");
        maxPriceField.setText("");
        statusMessageLabel.setText(" ");
        loadTypesIntoCombo();
        typeCombo.setSelectedIndex(0);
        populateTable(searchService.getAllVehicles());
    }

    private void performStatusUpdate() {
        int selectedRow = resultsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a vehicle from the table first.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Object currentStatusObj = tableModel.getValueAt(selectedRow, 6);
        if (currentStatusObj == VehicleStatus.Rented) {
            JOptionPane.showMessageDialog(this,
                    "Cannot manually change status of a rented vehicle. Return process handles it.",
                    "Update Rejected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String vehicleId = tableModel.getValueAt(selectedRow, 0).toString();
        VehicleStatus chosenStatus = (VehicleStatus) newStatusCombo.getSelectedItem();

        try {
            availabilityService.updateStatus(vehicleId, chosenStatus, currentUser);
            JOptionPane.showMessageDialog(this,
                    "Vehicle status updated successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            performSearch();
        } catch (SecurityException | IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Update Rejected",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Vehicle> vehicles) {
        tableModel.setRowCount(0);
        if (vehicles == null || vehicles.isEmpty()) {
            statusMessageLabel.setText("No matching vehicles found.");
            return;
        }

        statusMessageLabel.setText("Showing " + vehicles.size() + " vehicle(s).");
        for (Vehicle v : vehicles) {
            String typeName = (v.getVehicleType() != null) ? v.getVehicleType().getTypeName() : "-";
            Object[] row = {
                    v.getId(),
                    v.getBrand(),
                    v.getModel(),
                    v.getYear(),
                    v.getDailyPrice(),
                    typeName,
                    v.getVehicleStatus()
            };
            tableModel.addRow(row);
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);

            if (!isSelected) {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);

                if (value instanceof VehicleStatus) {
                    VehicleStatus status = (VehicleStatus) value;
                    if (status == VehicleStatus.Available) {
                        c.setBackground(new Color(212, 237, 218));
                        c.setForeground(new Color(21, 87, 36));
                    } else if (status == VehicleStatus.Rented) {
                        c.setBackground(new Color(248, 215, 218));
                        c.setForeground(new Color(114, 28, 36));
                    } else if (status == VehicleStatus.Maintenance) {
                        c.setBackground(new Color(255, 243, 205));
                        c.setForeground(new Color(133, 100, 4));
                    }
                }
            }
            return c;
        }
    }
}
