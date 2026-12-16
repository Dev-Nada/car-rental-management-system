package ui;

import model.User;
import model.Customer;
import model.Vehicle;

import repository.VehicleRepository;

import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerDashboard extends JFrame {

        private final User user;
        private final AuthService authService;
        private final AuthorizationService authorizationService;
        private final VehicleRepository vehicleRepository;
        private final VehicleSearchService vehicleSearchService;
        private final VehicleAvailabilityService vehicleAvailabilityService;
        private JLabel welcomeLabel;

        public CustomerDashboard(
                        User user,
                        AuthService authService,
                        AuthorizationService authorizationService,
                        VehicleRepository vehicleRepository,
                        VehicleSearchService vehicleSearchService,
                        VehicleAvailabilityService vehicleAvailabilityService) {

                this.user = user;
                this.authService = authService;
                this.authorizationService = authorizationService;
                this.vehicleRepository = vehicleRepository;
                this.vehicleSearchService = vehicleSearchService;
                this.vehicleAvailabilityService = vehicleAvailabilityService;

                setTitle("Car Rental System - Customer Dashboard");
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
                                "Customer Dashboard",
                                SwingConstants.CENTER);

                titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

                welcomeLabel = new JLabel(
                                "Welcome, " + user.getUsername(),
                                SwingConstants.CENTER);

                welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 15));

                headerPanel.add(titleLabel);
                headerPanel.add(welcomeLabel);

                mainPanel.add(headerPanel, BorderLayout.NORTH);

                JTabbedPane tabbedPane = new JTabbedPane();

                JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));

                JLabel dashboardMessage = new JLabel(
                                "Welcome to the Car Rental System",
                                SwingConstants.CENTER);

                dashboardMessage.setFont(new Font("Arial", Font.BOLD, 18));

                dashboardPanel.add(dashboardMessage, BorderLayout.CENTER);

                JPanel searchPanel = new VehicleSearchPanel(
                                vehicleRepository,
                                vehicleSearchService,
                                vehicleAvailabilityService,
                                authorizationService,
                                user);

                JPanel availabilityPanel = new JPanel(new BorderLayout(10, 10));

                availabilityPanel.setBorder(
                                BorderFactory.createEmptyBorder(20, 20, 20, 20));

                JLabel availabilityTitle = new JLabel(
                                "Available Vehicles", SwingConstants.CENTER);

                availabilityTitle.setFont(new Font("Arial", Font.BOLD, 18));

                String[] columns = {
                                "ID", "Brand", "Model", "Year", "Daily Price", "Status"
                };

                DefaultTableModel availabilityModel = new DefaultTableModel(columns, 0) {

                        @Override
                        public boolean isCellEditable(int row, int column) {
                                return false;
                        }
                };

                JTable availabilityTable = new JTable(availabilityModel);

                JButton refreshButton = new JButton("Refresh");

                Runnable loadAvailableVehicles = () -> {

                        availabilityModel.setRowCount(0);

                        for (Vehicle v : vehicleRepository.getAll()) {

                                if (vehicleAvailabilityService.isAvailable(v.getId())) {

                                        availabilityModel.addRow(new Object[] {
                                                        v.getId(),
                                                        v.getBrand(),
                                                        v.getModel(),
                                                        v.getYear(),
                                                        v.getDailyPrice(),
                                                        v.getVehicleStatus()
                                        });
                                }
                        }
                };

                loadAvailableVehicles.run();

                refreshButton.addActionListener(
                                e -> loadAvailableVehicles.run());

                availabilityPanel.add(
                                availabilityTitle, BorderLayout.NORTH);

                availabilityPanel.add(
                                new JScrollPane(availabilityTable),
                                BorderLayout.CENTER);

                JPanel refreshPanel = new JPanel(
                                new FlowLayout(FlowLayout.RIGHT));

                refreshPanel.add(refreshButton);

                availabilityPanel.add(
                                refreshPanel, BorderLayout.SOUTH);

                JPanel updateProfilePanel = createUpdateProfilePanel();

                tabbedPane.addTab("Dashboard", dashboardPanel);

                if (authorizationService.canSearchVehicles(user)) {
                        tabbedPane.addTab("Search Vehicles", searchPanel);
                }

                if (authorizationService.canViewVehicleAvailability(user)) {
                        tabbedPane.addTab("Vehicle Availability", availabilityPanel);
                }

                if (authorizationService.canUpdateProfile(user)) {
                        tabbedPane.addTab("Update Profile", updateProfilePanel);
                }

                mainPanel.add(tabbedPane, BorderLayout.CENTER);

                JButton logoutButton = new JButton("Logout");

                logoutButton.addActionListener(e -> {

                        authService.logout();
                        dispose();

                        new LoginFrame(
                                        authService,
                                        authorizationService,
                                        vehicleRepository,
                                        vehicleSearchService,
                                        vehicleAvailabilityService,
                                        null);
                });

                JPanel bottomPanel = new JPanel(
                                new FlowLayout(FlowLayout.RIGHT));

                bottomPanel.add(logoutButton);

                mainPanel.add(bottomPanel, BorderLayout.SOUTH);

                add(mainPanel);
        }

        private JPanel createUpdateProfilePanel() {

                Customer customer = (Customer) user;

                JPanel panel = new JPanel(new BorderLayout(10, 10));

                panel.setBorder(
                                BorderFactory.createEmptyBorder(25, 50, 25, 50));

                JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));

                JTextField usernameField = new JTextField(customer.getUsername());

                JPasswordField passwordField = new JPasswordField(customer.getPassword());

                JTextField phoneField = new JTextField(customer.getPhoneNumber());

                JTextField addressField = new JTextField(customer.getAddress());

                JTextField licenseField = new JTextField(customer.getDrivingLicense());

                formPanel.add(new JLabel("Username:"));
                formPanel.add(usernameField);

                formPanel.add(new JLabel("Password:"));
                formPanel.add(passwordField);

                formPanel.add(new JLabel("Phone Number:"));
                formPanel.add(phoneField);

                formPanel.add(new JLabel("Address:"));
                formPanel.add(addressField);

                formPanel.add(new JLabel("Driving License:"));
                formPanel.add(licenseField);

                JButton saveButton = new JButton("Save Changes");

                saveButton.addActionListener(e -> {

                        String username = usernameField.getText().trim();

                        String password = new String(passwordField.getPassword()).trim();

                        String phone = phoneField.getText().trim();
                        String address = addressField.getText().trim();
                        String license = licenseField.getText().trim();

                        if (username.isEmpty() || password.isEmpty()
                                        || phone.isEmpty() || address.isEmpty()
                                        || license.isEmpty()) {

                                JOptionPane.showMessageDialog(
                                                panel,
                                                "Please fill in all fields.");

                                return;
                        }

                        customer.setUsername(username);
                        customer.setPassword(password);
                        customer.setPhoneNumber(phone);
                        customer.setAddress(address);
                        customer.setDrivingLicense(license);

                        authService.updateUser(
                                        customer.getUserid(), customer);

                        welcomeLabelUpdate(username);

                        JOptionPane.showMessageDialog(
                                        panel,
                                        "Profile updated successfully!");
                });

                JPanel buttonPanel = new JPanel();
                buttonPanel.add(saveButton);

                panel.add(formPanel, BorderLayout.CENTER);
                panel.add(buttonPanel, BorderLayout.SOUTH);

                return panel;
        }

        private void welcomeLabelUpdate(String username) {
                if (welcomeLabel != null) {
                        welcomeLabel.setText("Welcome, " + username);
                }
        }
}