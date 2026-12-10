
package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AdminDashboard extends JFrame{

    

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
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel titleLabel = new JLabel(
            "Admin Dashboard",
            SwingConstants.CENTER
        );

        JLabel welcomeLabel = new JLabel(
            "Welcome, " + user.getUsername(),
            SwingConstants.CENTER
        );

        JButton manageUsersButton= new JButton(" Manage Users");
        JButton manageVehiclesButton = new JButton("Manage Vehicles ");
        JButton manageTypesButton = new JButton("Manage Vehicles Type ");
        JButton reportsButton = new JButton(" View Reports ");


        manageUsersButton.setEnabled(authorizationService.canManageUsers(user));
        manageTypesButton.setEnabled(authorizationService.canManageVehicleTypes(user));
        manageVehiclesButton.setEnabled(authorizationService.canManageVehicles(user));
        reportsButton.setEnabled(authorizationService.canViewReports(user));










JButton logoutButton = new JButton("Logout");

        JPanel centerPanel = new JPanel(new GridLayout(6, 1, 10, 10));
       
        centerPanel.add( titleLabel );
        centerPanel.add( welcomeLabel );
        centerPanel.add( manageUsersButton );
        centerPanel.add( manageVehiclesButton );
        centerPanel.add( manageTypesButton );
        centerPanel.add(reportsButton);
         mainPanel.add(centerPanel, BorderLayout.CENTER);
         mainPanel.add(logoutButton, BorderLayout.SOUTH);

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                authService.logout();

                dispose();

                new LoginFrame(authService, authorizationService);
            }
        });

        add(mainPanel);
    }
}
