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

public class LoginFrame extends JFrame {

    private final AuthorizationService authorizationService;
    private final AuthService authService;
    private final VehicleRepository vehicleRepository;
    private final VehicleSearchService vehicleSearchService;
    private final VehicleAvailabilityService vehicleAvailabilityService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel messageLabel;

    public LoginFrame(AuthService authService, AuthorizationService authorizationService) {
        this(authService, authorizationService, null, null, null);
    }

    public LoginFrame(AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService) {
        this.authService = authService;
        this.authorizationService = authorizationService;
        this.vehicleRepository = vehicleRepository;
        this.vehicleSearchService = vehicleSearchService;
        this.vehicleAvailabilityService = vehicleAvailabilityService;

        setTitle("Car Rental System - Login");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();
        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = authService.login(username, password);

        if (user != null) {
            messageLabel.setText("Login successful!");

            if (authorizationService.isAdmin(user)) {
                new AdminDashboard(user, authService, authorizationService);
            } else if (authorizationService.isEmployee(user)) {
                new EmployeeDashboard(
                        user,
                        authService,
                        authorizationService,
                        vehicleRepository,
                        vehicleSearchService,
                        vehicleAvailabilityService);
            } else if (authorizationService.isCustomer(user)) {
                new CustomerDashboard(
                        user,
                        authService,
                        authorizationService,
                        vehicleRepository,
                        vehicleSearchService,
                        vehicleAvailabilityService);
            }

            dispose();
        } else {
            messageLabel.setText("Invalid username or password!");
        }
    }

    private void createComponents() {
        JPanel mainpanel = new JPanel();
        mainpanel.setLayout(new GridLayout(5, 1, 10, 10));
        mainpanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel titLabel = new JLabel("Car Rental System", SwingConstants.CENTER);
        JPanel usernamePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JLabel usernameLabel = new JLabel("username: ");
        usernameField = new JTextField();

        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameField);

        JPanel passwordPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JLabel passwordLabel = new JLabel("password: ");
        passwordField = new JPasswordField();

        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordField);

        loginButton = new JButton("login");
        messageLabel = new JLabel(" ", SwingConstants.CENTER);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        mainpanel.add(titLabel);
        mainpanel.add(usernamePanel);
        mainpanel.add(passwordPanel);
        mainpanel.add(loginButton);
        mainpanel.add(messageLabel);

        add(mainpanel);
    }
}