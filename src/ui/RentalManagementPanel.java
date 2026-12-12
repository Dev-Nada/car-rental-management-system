package ui;

import model.Customer;
import model.Rental;
import model.RentalStatus;
import model.User;
import model.Vehicle;
import service.AuthorizationService;
import service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RentalManagementPanel extends JPanel {
    private final RentalService rentalService;
    private final User currentUser;

    private final JTextField rentalIdField = new JTextField(12);
    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JComboBox<Vehicle> vehicleCombo = new JComboBox<>();
    private final JTextField startDateField = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField expectedReturnField = new JTextField(LocalDate.now().plusDays(1).toString(), 12);
    private final JLabel costValueLabel = new JLabel("0.00");

    private final JButton calculateButton = new JButton("Calculate Cost");
    private final JButton createButton = new JButton("Create Rental");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");

    private final DefaultTableModel tableModel;
    private final JTable rentalsTable;

    public RentalManagementPanel(RentalService rentalService,
                                 AuthorizationService authorizationService,
                                 User currentUser,
                                 List<Customer> customers,
                                 List<Vehicle> vehicles) {
        this.rentalService = rentalService;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        if (customers != null) {
            for (Customer c : customers) {
                customerCombo.addItem(c);
            }
        }
        if (vehicles != null) {
            for (Vehicle v : vehicles) {
                vehicleCombo.addItem(v);
            }
        }

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 6, 6));
        formPanel.add(new JLabel("Rental ID:"));
        formPanel.add(rentalIdField);

        formPanel.add(new JLabel("Customer:"));
        formPanel.add(customerCombo);

        formPanel.add(new JLabel("Vehicle:"));
        formPanel.add(vehicleCombo);

        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Expected Return (YYYY-MM-DD):"));
        formPanel.add(expectedReturnField);

        formPanel.add(new JLabel("Total Cost:"));
        formPanel.add(costValueLabel);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.add(calculateButton);
        buttonsPanel.add(createButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(refreshButton);

        boolean canCreate = authorizationService == null
                || currentUser == null
                || authorizationService.canCreateRental(currentUser);
        createButton.setEnabled(canCreate);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        String[] columns = {
                "Rental ID", "Customer ID", "Vehicle ID", "Start Date", "Expected Return", "Total Cost", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalsTable = new JTable(tableModel);
        rentalsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(rentalsTable), BorderLayout.CENTER);

        calculateButton.addActionListener(e -> performCalculateCost());
        createButton.addActionListener(e -> performCreateRental());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshData());

        refreshData();
    }

    private void performCalculateCost() {
        try {
            Vehicle vehicle = (Vehicle) vehicleCombo.getSelectedItem();
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate expectedReturn = LocalDate.parse(expectedReturnField.getText().trim());

            double cost = rentalService.calculateCost(vehicle, start, expectedReturn);
            costValueLabel.setText(String.format("%.2f", cost));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performCreateRental() {
        try {
            String rentalId = rentalIdField.getText().trim();
            Customer customer = (Customer) customerCombo.getSelectedItem();
            Vehicle vehicle = (Vehicle) vehicleCombo.getSelectedItem();
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate expectedReturn = LocalDate.parse(expectedReturnField.getText().trim());

            double cost = rentalService.calculateCost(vehicle, start, expectedReturn);
            costValueLabel.setText(String.format("%.2f", cost));

            Rental created = (currentUser != null)
                    ? rentalService.createRental(currentUser, rentalId, customer, vehicle, start, expectedReturn)
                    : rentalService.createRental(rentalId, customer, vehicle, start, expectedReturn);

            if (created == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not create rental. Check ID, vehicle availability, or overlapping dates.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            clearFields();
            refreshData();
            JOptionPane.showMessageDialog(this, "Rental created.");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SecurityException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        rentalsTable.clearSelection();
        rentalIdField.setText("");
        startDateField.setText(LocalDate.now().toString());
        expectedReturnField.setText(LocalDate.now().plusDays(1).toString());
        costValueLabel.setText("0.00");
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        if (rentalService == null) {
            return;
        }
        for (Rental r : rentalService.getAllRentals()) {
            String customerId = (r.getCustomer() != null) ? String.valueOf(r.getCustomer().getUserid()) : "";
            String vehicleId = (r.getVehicle() != null) ? r.getVehicle().getId() : "";
            RentalStatus status = (r.getStatus() != null)
                    ? r.getStatus()
                    : (r.getActualReturnDate() != null ? RentalStatus.Completed : RentalStatus.Active);

            tableModel.addRow(new Object[]{
                    r.getRentalId(),
                    customerId,
                    vehicleId,
                    r.getStartDate(),
                    r.getExpectedReturnDate(),
                    r.getTotalCost(),
                    status
            });
        }
    }
}
