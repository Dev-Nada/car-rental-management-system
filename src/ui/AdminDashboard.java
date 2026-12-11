
package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import repository.VehicleRepository;
import service.VehicleService;

public class AdminDashboard extends JFrame {

    private User user;
    private AuthService authService;
    private AuthorizationService authorizationService;

    public AdminDashboard(User user, AuthService authService, AuthorizationService authorizationService) {

        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;

        setTitle("Car Rental System - Admin Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();

        setVisible(true);
    }

    private void createComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel(
                "Admin Dashboard",
                SwingConstants.CENTER);

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername(),
                SwingConstants.CENTER);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel manageUsersPanel = new JPanel();
    ////////////////////////////// Manage Vehicles and Manage Vehicle Types panels
        VehicleRepository vehicleRepository = new VehicleRepository();
        VehicleService vehicleService = new VehicleService(vehicleRepository);
        
        JPanel reportsPanel = new JPanel();

        dashboardPanel.add(titleLabel);
        dashboardPanel.add(welcomeLabel);

        tabbedPane.addTab("Dashboard", dashboardPanel);

        if (authorizationService.canManageUsers(user)) {
            tabbedPane.addTab("Manage Users", manageUsersPanel);
        }

        if (authorizationService.canManageVehicles(user)) {
    
        tabbedPane.addTab("Manage Vehicles",
            new VehicleAdministrationPanel(vehicleService));
    }
    
    if (authorizationService.canManageVehicleTypes(user)) {
    
        tabbedPane.addTab("Manage Vehicle Types",
            new VehicleTypesPanel(vehicleService));
}

        if (authorizationService.canViewReports(user)) {
            tabbedPane.addTab("View Reports", reportsPanel);
        }

        tabbedPane.addChangeListener(e -> {
        
            Component selected = tabbedPane.getSelectedComponent();
        
            if (selected instanceof VehicleAdministrationPanel) {
        
                ((VehicleAdministrationPanel) selected).refreshData();
        
            } else if (selected instanceof VehicleTypesPanel) {
        
                ((VehicleTypesPanel) selected).refreshData();
            }
        });
        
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
