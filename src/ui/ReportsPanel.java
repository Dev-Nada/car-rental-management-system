package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.RentalReport;
import model.RevenueReport;
import model.VehicleReport;
import service.ReportService;

public class ReportsPanel extends JPanel {
    private final ReportService reportService;
    private final DefaultTableModel rentalModel = readOnlyModel(new String[] {
            "Rental ID", "Customer", "Vehicle", "Start Date", "Expected Return", "Actual Return", "Status",
            "Total Cost" });
    private final DefaultTableModel vehicleModel = readOnlyModel(new String[] {
            "Vehicle ID", "Brand", "Model", "Type", "Status" });
    private final JTextField fromField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField toField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField revenueFromField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField revenueToField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField customerIdField = new JTextField(8);
    private final JTextField vehicleIdField = new JTextField(8);
    private final JLabel revenueLabel = new JLabel("Total revenue: 0.00 | Completed rentals: 0");

    public ReportsPanel(ReportService reportService) {
        if (reportService == null)
            throw new IllegalArgumentException("ReportService cannot be null.");
        this.reportService = reportService;
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rental Reports", createRentalTab());
        tabs.addTab("Vehicle Reports", createVehicleTab());
        tabs.addTab("Revenue Reports", createRevenueTab());
        add(tabs, BorderLayout.CENTER);
        loadVehicles();
    }

    private JPanel createRentalTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filters = new JPanel(new java.awt.GridLayout(3, 1));
        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel customerRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel vehicleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton dateButton = new JButton("Filter by Date");
        JButton allButton = new JButton("View All");
        JButton customerButton = new JButton("Filter by Customer ID");
        JButton vehicleButton = new JButton("Filter by Vehicle ID");

        dateRow.add(new JLabel("From (yyyy-MM-dd):"));
        dateRow.add(fromField);
        dateRow.add(new JLabel("To:"));
        dateRow.add(toField);
        dateRow.add(dateButton);
        dateRow.add(allButton);
        customerRow.add(new JLabel("Customer ID:"));
        customerRow.add(customerIdField);
        customerRow.add(customerButton);
        vehicleRow.add(new JLabel("Vehicle ID:"));
        vehicleRow.add(vehicleIdField);
        vehicleRow.add(vehicleButton);
        filters.add(dateRow);
        filters.add(customerRow);
        filters.add(vehicleRow);

        dateButton.addActionListener(e -> runSafely(
                () -> showRentals(reportService.getRentalsByDate(readDate(fromField), readDate(toField)))));
        customerButton.addActionListener(e -> runSafely(() -> showRentals(
                reportService.getRentalsByCustomer(Integer.parseInt(customerIdField.getText().trim())))));
        vehicleButton.addActionListener(
                e -> runSafely(() -> showRentals(reportService.getRentalsByVehicle(vehicleIdField.getText().trim()))));
        allButton.addActionListener(e -> {
            customerIdField.setText("");
            vehicleIdField.setText("");
            fromField.setText(LocalDate.now().withDayOfMonth(1).toString());
            toField.setText(LocalDate.now().toString());
            showRentals(reportService.getRentalsByDate(LocalDate.MIN, LocalDate.MAX));
        });

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(rentalModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createVehicleTab() {
        JPanel panel = new JPanel(new BorderLayout());
        JButton refresh = new JButton("Refresh Vehicles");
        refresh.addActionListener(e -> loadVehicles());
        panel.add(refresh, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(vehicleModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRevenueTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton calculate = new JButton("Calculate Revenue");
        filters.add(new JLabel("From (yyyy-MM-dd):"));
        filters.add(revenueFromField);
        filters.add(new JLabel("To:"));
        filters.add(revenueToField);
        filters.add(calculate);
        calculate.addActionListener(e -> runSafely(() -> {
            RevenueReport report = reportService.getRevenueReport(readDate(revenueFromField), readDate(revenueToField));
            revenueLabel.setText(String.format("Total revenue: %.2f | Completed rentals: %d",
                    report.getTotalRevenue(), report.getCompletedRentalCount()));
        }));
        panel.add(filters, BorderLayout.NORTH);
        panel.add(revenueLabel, BorderLayout.CENTER);
        return panel;
    }

    private void showRentals(List<RentalReport> reports) {
        rentalModel.setRowCount(0);
        for (RentalReport r : reports) {
            rentalModel.addRow(new Object[] { r.getRentalId(), r.getCustomerName(), r.getVehicleDescription(),
                    r.getStartDate(), r.getExpectedReturnDate(), r.getActualReturnDate(), r.getStatus(),
                    r.getTotalCost() });
        }
    }

    private void loadVehicles() {
        vehicleModel.setRowCount(0);
        for (VehicleReport v : reportService.getVehicleReports()) {
            vehicleModel
                    .addRow(new Object[] { v.getVehicleId(), v.getBrand(), v.getModel(), v.getType(), v.getStatus() });
        }
    }

    private LocalDate readDate(JTextField field) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter dates as yyyy-MM-dd.");
        }
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Report error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
