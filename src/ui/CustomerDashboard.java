package ui;

public class CustomerDashboard {
    
}
package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;

import javax.swing.*;

public class CustomerDashboard extends JFrame {

    private User user;
    private AuthService authService;
    private AuthorizationService authorizationService;

    public CustomerDashboard(User user,
                             AuthService authService,
                             AuthorizationService authorizationService) {

        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;

        setTitle("Customer Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setVisible(true);
    }
}
