package ui;

import model.User;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class CustomerDashboard extends JFrame {

    private User user;
    private AuthService authService;
    private AuthorizationService authorizationService;
    private VehicleRepository vehicleRepository;
    private VehicleSearchService vehicleSearchService;
    private VehicleAvailabilityService vehicleAvailabilityService;

    public CustomerDashboard(User user, AuthService authService, AuthorizationService authorizationService) {
        this(user, authService, authorizationService, null, null, null);
    }

    public CustomerDashboard(User user,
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

        setTitle("Customer Dashboard");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();
        setVisible(true);
    }

    private JPanel buildVehicleSearchTab() {
        if (vehicleRepository != null && vehicleSearchService != null && vehicleAvailabilityService != null) {
            return new VehicleSearchPanel(
                    vehicleRepository,
                    vehicleSearchService,
                    vehicleAvailabilityService,
                    authorizationService,
                    user);
        }
        return new JPanel();
    }

    private void createComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Customer Dashboard", SwingConstants.CENTER);
        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername(), SwingConstants.CENTER);
        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel searchPanel = buildVehicleSearchTab();
        JPanel availabilityPanel = buildVehicleSearchTab();
        JPanel updateProfilePanel = new JPanel();

        dashboardPanel.add(titleLabel);
        dashboardPanel.add(welcomeLabel);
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

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authService.logout();
                dispose();
                new LoginFrame(authService, authorizationService);
            }
        });

        mainPanel.add(logoutButton, BorderLayout.SOUTH);

        add(mainPanel);
    }
}