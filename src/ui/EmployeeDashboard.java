
package ui;

import model.User;
import model.Customer;
import model.Vehicle;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;
import service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDashboard extends JFrame {

    private final User user;
    private final AuthService authService;
    private final AuthorizationService authorizationService;
    private final VehicleRepository vehicleRepository;
    private final VehicleSearchService vehicleSearchService;
    private final VehicleAvailabilityService vehicleAvailabilityService;
    private final RentalService rentalService;

    public EmployeeDashboard(
            User user,
            AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService,
            RentalService rentalService) {

        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;
        this.vehicleRepository = vehicleRepository;
        this.vehicleSearchService = vehicleSearchService;
        this.vehicleAvailabilityService = vehicleAvailabilityService;
        this.rentalService = rentalService;

        setTitle("Car Rental System - Employee Dashboard");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();

        setVisible(true);
    }

    private void createComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JLabel titleLabel = new JLabel(
                "Employee Dashboard",
                SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername(),
                SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 15));

        headerPanel.add(titleLabel);
        headerPanel.add(welcomeLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new VehicleSearchPanel(
                vehicleRepository,
                vehicleSearchService,
                vehicleAvailabilityService,
                authorizationService,
                user
        );

        JPanel availabilityPanel = new JPanel(new BorderLayout(10, 10));
        availabilityPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel availabilityTitle = new JLabel(
                "Available Vehicles",
                SwingConstants.CENTER);
        availabilityTitle.setFont(new Font("Arial", Font.BOLD, 18));

        String[] availabilityColumns = {
                "ID", "Brand", "Model", "Year", "Daily Price", "Status"
        };

        DefaultTableModel availabilityModel =
                new DefaultTableModel(availabilityColumns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        JTable availabilityTable = new JTable(availabilityModel);

        JButton refreshAvailabilityButton = new JButton("Refresh");

        for (Vehicle v : vehicleRepository.getAll()) {
            if (vehicleAvailabilityService.isAvailable(v.getId())) {
                availabilityModel.addRow(new Object[]{
                        v.getId(),
                        v.getBrand(),
                        v.getModel(),
                        v.getYear(),
                        v.getDailyPrice(),
                        v.getVehicleStatus()
                });
            }
        }

        refreshAvailabilityButton.addActionListener(e -> {
            availabilityModel.setRowCount(0);

            for (Vehicle v : vehicleRepository.getAll()) {
                if (vehicleAvailabilityService.isAvailable(v.getId())) {
                    availabilityModel.addRow(new Object[]{
                            v.getId(),
                            v.getBrand(),
                            v.getModel(),
                            v.getYear(),
                            v.getDailyPrice(),
                            v.getVehicleStatus()
                    });
                }
            }
        });

        availabilityPanel.add(availabilityTitle, BorderLayout.NORTH);
        availabilityPanel.add(
                new JScrollPane(availabilityTable),
                BorderLayout.CENTER);

        JPanel availabilityBottom =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));
        availabilityBottom.add(refreshAvailabilityButton);

        availabilityPanel.add(availabilityBottom, BorderLayout.SOUTH);

        List<Customer> customers = new ArrayList<>();

        for (User u : authService.getAllUsers()) {
            if (u instanceof Customer) {
                customers.add((Customer) u);
            }
        }

        JPanel createRentalPanel = new RentalManagementPanel(
                rentalService,
                authorizationService,
                user,
                customers,
                vehicleRepository.getAll()
        );

        JPanel manageRentalPanel =
                new JPanel(new BorderLayout(10, 10));

        manageRentalPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel manageTitle = new JLabel(
                "Modify / Cancel Rental",
                SwingConstants.CENTER);

        JTextField rentalIdField = new JTextField(15);
        JTextField startDateField = new JTextField(15);
        JTextField expectedDateField = new JTextField(15);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Rental ID:"));
        formPanel.add(rentalIdField);

        formPanel.add(new JLabel("New Start Date (yyyy-mm-dd):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("New Expected Return Date:"));
        formPanel.add(expectedDateField);

        JButton updateButton = new JButton("Update Rental");
        JButton cancelButton = new JButton("Cancel Rental");

        formPanel.add(updateButton);
        formPanel.add(cancelButton);

        updateButton.addActionListener(e -> {

            try {
                String id = rentalIdField.getText().trim();

                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            this, "Enter Rental ID.");
                    return;
                }

                LocalDate start =
                        LocalDate.parse(startDateField.getText().trim());

                LocalDate expected =
                        LocalDate.parse(expectedDateField.getText().trim());

                boolean success =
                        rentalService.updateRental(id, start, expected);

                JOptionPane.showMessageDialog(
                        this,
                        success ? "Rental updated successfully!"
                                : "Rental not found or cannot be updated."
                );

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this, "Invalid date. Use yyyy-mm-dd.");
            }
        });

        cancelButton.addActionListener(e -> {

            String id = rentalIdField.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Enter Rental ID.");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to cancel this rental?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                boolean success = rentalService.cancelRental(id);

                JOptionPane.showMessageDialog(
                        this,
                        success ? "Rental cancelled successfully!"
                                : "Rental not found or cannot be cancelled."
                );
            }
        });

        manageRentalPanel.add(manageTitle, BorderLayout.NORTH);
        manageRentalPanel.add(formPanel, BorderLayout.CENTER);

        JPanel returnVehiclePanel =
                new ReturnVehiclePanel(rentalService);

        JPanel updateStatusPanel = new VehicleSearchPanel(
                vehicleRepository,
                vehicleSearchService,
                vehicleAvailabilityService,
                authorizationService,
                user
        );

        JLabel dashboardMessage = new JLabel(
                "Welcome to the Car Rental Management System",
                SwingConstants.CENTER);

        dashboardMessage.setFont(new Font("Arial", Font.BOLD, 18));

        dashboardPanel.add(dashboardMessage, BorderLayout.CENTER);

        tabbedPane.addTab("Dashboard", dashboardPanel);

        if (authorizationService.canSearchVehicles(user)) {
            tabbedPane.addTab("Search Vehicles", searchPanel);
        }

        if (authorizationService.canViewVehicleAvailability(user)) {
            tabbedPane.addTab("Availability", availabilityPanel);
        }

        if (authorizationService.canCreateRental(user)) {
            tabbedPane.addTab("Create Rental", createRentalPanel);
        }

        if (authorizationService.canModifyOrCancelRental(user)) {
            tabbedPane.addTab("Modify / Cancel Rental", manageRentalPanel);
        }

        if (authorizationService.canReturnVehicle(user)) {
            tabbedPane.addTab("Return Vehicle", returnVehiclePanel);
        }

        if (authorizationService.canUpdateVehicleStatus(user)) {
            tabbedPane.addTab("Update Vehicle Status", updateStatusPanel);
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                authService.logout();
                dispose();

                new LoginFrame(
                        authService,
                        authorizationService,
                        vehicleRepository,
                        vehicleSearchService,
                        vehicleAvailabilityService,
                        null,
                        null,
                        rentalService
                );
            }
        });

        JPanel bottomPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(logoutButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

}
