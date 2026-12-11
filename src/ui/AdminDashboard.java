
package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboard extends JFrame {

    private final User user;
    private final AuthService authService;
    private final AuthorizationService authorizationService;

    public AdminDashboard(User user, AuthService authService,
            AuthorizationService authorizationService) {

        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;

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

        headerPanel.add(titleLabel);
        headerPanel.add(welcomeLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

       
        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        JPanel manageUsersPanel = createSectionPanel("Manage Users");
        JPanel manageVehiclesPanel = createSectionPanel("Manage Vehicles");
        JPanel manageTypesPanel = createSectionPanel("Manage Vehicle Types");
        JPanel reportsPanel = createSectionPanel("View Reports");


        JLabel dashboardMessage = new JLabel(
                "Welcome to the Car Rental Management System",
                SwingConstants.CENTER);

        dashboardMessage.setFont(new Font("Arial", Font.BOLD, 18));

        dashboardPanel.add(dashboardMessage, BorderLayout.CENTER);

        tabbedPane.addTab("Dashboard", dashboardPanel);

     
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
                new LoginFrame(authService, authorizationService);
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
