package ui;

import model.User;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EmployeeDashboard extends JFrame {

    private final User user;
    private final AuthService authService;
    private final AuthorizationService authorizationService;
    private final VehicleRepository vehicleRepository;
    private final VehicleSearchService vehicleSearchService;
    private final VehicleAvailabilityService vehicleAvailabilityService;

    public EmployeeDashboard(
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
        JPanel searchPanel = createSectionPanel("Search Vehicles");
        JPanel availabilityPanel = createSectionPanel("Vehicle Availability");
        JPanel createRentalPanel = createSectionPanel("Create Rental");
        JPanel manageRentalPanel = createSectionPanel("Modify / Cancel Rental");
        JPanel returnVehiclePanel = createSectionPanel("Return Vehicle");
        JPanel updateStatusPanel = createSectionPanel("Update Vehicle Status");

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
                        vehicleAvailabilityService);
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createSectionPanel(String title) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel message = new JLabel(
                "This section will be implemented.",
                SwingConstants.CENTER);

        panel.add(sectionTitle, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);

        return panel;
    }
}
