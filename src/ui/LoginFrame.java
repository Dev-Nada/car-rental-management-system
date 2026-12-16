package ui;

import model.User;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;
import service.VehicleService;
import service.ReportService;
import service.RentalService;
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
    private final VehicleService vehicleService;
    private final ReportService reportService;
    private final RentalService rentalService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel messageLabel;

    private static VehicleService savedVehicleService;
    private static ReportService savedReportService;
    private static RentalService savedRentalService;

    public LoginFrame(AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService,
            VehicleService vehicleService) {

        this(authService, authorizationService, vehicleRepository,
                vehicleSearchService, vehicleAvailabilityService,
                vehicleService, null, null);
    }

    public LoginFrame(AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService,
            VehicleService vehicleService,
            ReportService reportService) {

        this(authService, authorizationService, vehicleRepository,
                vehicleSearchService, vehicleAvailabilityService,
                vehicleService, reportService, null);
    }

    public LoginFrame(AuthService authService,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            VehicleSearchService vehicleSearchService,
            VehicleAvailabilityService vehicleAvailabilityService,
            VehicleService vehicleService,
            ReportService reportService,
            RentalService rentalService) {

        this.authService = authService;
        if (rentalService != null) {
            savedRentalService = rentalService;
        }
        this.rentalService = savedRentalService;
        this.authorizationService = authorizationService;
        this.vehicleRepository = vehicleRepository;
        this.vehicleSearchService = vehicleSearchService;
        this.vehicleAvailabilityService = vehicleAvailabilityService;
        if (vehicleService != null) {
            savedVehicleService = vehicleService;
        }
        this.vehicleService = savedVehicleService;
        if (reportService != null) {
            savedReportService = reportService;
        }
        this.reportService = savedReportService;

        setTitle("Car Rental System - Login");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();
        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = authService.login(username, password);

        if (user == null) {
            messageLabel.setText("Invalid username or password!");
            return;
        }

        messageLabel.setText("Login successful!");

        if (authorizationService.isAdmin(user)) {
            new AdminDashboard(user, authService, authorizationService,
                    vehicleRepository, vehicleSearchService,
                    vehicleAvailabilityService, vehicleService, reportService);
            dispose();

        } else if (authorizationService.isEmployee(user)) {
            new EmployeeDashboard(user, authService, authorizationService,
                    vehicleRepository, vehicleSearchService,
                    vehicleAvailabilityService, rentalService);
            dispose();

        } else if (authorizationService.isCustomer(user)) {
            try {
                new CustomerDashboard(user, authService, authorizationService,
                        vehicleRepository, vehicleSearchService,
                        vehicleAvailabilityService);
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, ex.toString(),
                        "Customer Dashboard Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            messageLabel.setText("No dashboard assigned for this user role.");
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