package ui;

import model.User;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;
import service.VehicleService;
import service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboard extends JFrame {

    private final User user;
    private final AuthService authService;
    private final AuthorizationService authorizationService;
    private final VehicleRepository vehicleRepository;
    private final VehicleSearchService vehicleSearchService;
    private final VehicleAvailabilityService vehicleAvailabilityService;
    private final VehicleService vehicleService;
    private ReportService reportService;

    public AdminDashboard(User user, AuthService authService,
            AuthorizationService authorizationService) {

        this(user, authService, authorizationService,
                null, null, null, null, null);
    }

    public AdminDashboard(
            User user,
            AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService,
            VehicleService vehicleService,
            ReportService reportService) {

        this.user = user;
        this.vehicleService = vehicleService;
        this.authService = authService;
        this.authorizationService = authorizationService;
        this.vehicleRepository = vehicleRepository;
        this.vehicleSearchService = vehicleSearchService;
        this.vehicleAvailabilityService = vehicleAvailabilityService;
        this.reportService = reportService;

        setTitle("Car Rental System - Admin Dashboard");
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
                "Admin Dashboard",
                SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername(),
                SwingConstants.CENTER);

        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        JPanel updateProfilePanel = new UpdateProfilePanel(user, authService, welcomeLabel);

        headerPanel.add(titleLabel);
        headerPanel.add(welcomeLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        JPanel manageUsersPanel = new ManageUsersPanel(authService);
        JPanel manageVehiclesPanel = new VehicleAdministrationPanel(vehicleService);
        JPanel manageTypesPanel = new VehicleTypesPanel(vehicleService);
        JPanel reportsPanel = new ReportsPanel(reportService);
        JLabel dashboardMessage = new JLabel(
                "Welcome to the Car Rental Management System",
                SwingConstants.CENTER);

        dashboardMessage.setFont(new Font("Arial", Font.BOLD, 18));

        dashboardPanel.add(dashboardMessage, BorderLayout.CENTER);

        tabbedPane.addTab("Dashboard", dashboardPanel);
        if (authorizationService.canUpdateProfile(user)) {
            tabbedPane.addTab("Update Profile", updateProfilePanel);
        }
        if (authorizationService.canManageUsers(user)) {
            tabbedPane.addTab("Manage Users", manageUsersPanel);
        }

        if (authorizationService.canManageVehicles(user)) {
            tabbedPane.addTab("Manage Vehicles", manageVehiclesPanel);
        }

        if (authorizationService.canManageVehicleTypes(user)) {
            tabbedPane.addTab("Vehicle Types", manageTypesPanel);
        }

        if (authorizationService.canViewReports(user)) {
            tabbedPane.addTab("Reports", reportsPanel);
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
                        vehicleService,
                        reportService);
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

}
