package ui;

import model.Customer;
import model.Rental;
import model.User;
import model.Vehicle;
import service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class CreateRentalFrame extends JFrame {
    private final RentalService rentalService;
    private final User currentUser;

    private final JTextField rentalIdField = new JTextField(12);
    private final JComboBox<Customer> customerComboBox = new JComboBox<>();
    private final JComboBox<Vehicle> vehicleComboBox = new JComboBox<>();
    private final JTextField startDateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField expectedReturnDateField = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final JLabel costValueLabel = new JLabel("0.00");
    private final DefaultTableModel tableModel;

    public CreateRentalFrame(RentalService rentalService,
                             User currentUser,
                             List<Customer> customers,
                             List<Vehicle> vehicles) {
        super("Create Rental");
        this.rentalService = rentalService;
        this.currentUser = currentUser;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 460);
        setLocationRelativeTo(null);

        if (customers != null) {
            for (Customer c : customers) {
                customerComboBox.addItem(c);
            }
        }
        if (vehicles != null) {
            for (Vehicle v : vehicles) {
                vehicleComboBox.addItem(v);
            }
        }

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 6, 6));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Rental ID:"));
        formPanel.add(rentalIdField);

        formPanel.add(new JLabel("Customer:"));
        formPanel.add(customerComboBox);

        formPanel.add(new JLabel("Vehicle:"));
        formPanel.add(vehicleComboBox);

        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Expected Return Date (YYYY-MM-DD):"));
        formPanel.add(expectedReturnDateField);

        JButton calculateButton = new JButton("Calculate Cost");
        formPanel.add(calculateButton);
        formPanel.add(costValueLabel);

        JButton createButton = new JButton("Create Rental");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(createButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        String[] columns = {"Rental ID", "Customer ID", "Vehicle ID", "Start Date", "Expected Return", "Total Cost"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable rentalsTable = new JTable(tableModel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(rentalsTable), BorderLayout.CENTER);

        calculateButton.addActionListener(e -> handleCalculateCost());
        createButton.addActionListener(e -> handleCreateRental());
        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    private void handleCalculateCost() {
        try {
            Vehicle vehicle = (Vehicle) vehicleComboBox.getSelectedItem();
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate expectedReturn = LocalDate.parse(expectedReturnDateField.getText().trim());

            double cost = rentalService.calculateCost(vehicle, start, expectedReturn);
            costValueLabel.setText(String.format("%.2f", cost));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCreateRental() {
        try {
            String rentalId = rentalIdField.getText().trim();
            Customer customer = (Customer) customerComboBox.getSelectedItem();
            Vehicle vehicle = (Vehicle) vehicleComboBox.getSelectedItem();
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate expectedReturn = LocalDate.parse(expectedReturnDateField.getText().trim());

            double cost = rentalService.calculateCost(vehicle, start, expectedReturn);
            costValueLabel.setText(String.format("%.2f", cost));

            Rental created = (currentUser != null)
                    ? rentalService.createRental(currentUser, rentalId, customer, vehicle, start, expectedReturn)
                    : rentalService.createRental(rentalId, customer, vehicle, start, expectedReturn);

            if (created == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not create rental. Check ID, availability, or overlapping dates.",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JOptionPane.showMessageDialog(this, "Rental created.", "Success", JOptionPane.INFORMATION_MESSAGE);
            rentalIdField.setText("");
            refreshTable();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SecurityException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        if (rentalService == null) {
            return;
        }
        List<Rental> rentals = rentalService.getAllRentals();
        for (Rental r : rentals) {
            String custId = (r.getCustomer() != null) ? String.valueOf(r.getCustomer().getUserid()) : "";
            String vehId = (r.getVehicle() != null) ? r.getVehicle().getId() : "";
            tableModel.addRow(new Object[]{
                    r.getRentalId(),
                    custId,
                    vehId,
                    r.getStartDate(),
                    r.getExpectedReturnDate(),
                    r.getTotalCost()
            });
        }
    }
}
