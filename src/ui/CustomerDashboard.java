
package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class CustomerDashboard extends JFrame {

    private User user;
    private AuthService authService;
    private AuthorizationService authorizationService;

    public CustomerDashboard(User user, AuthService authService, AuthorizationService authorizationService){

        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;

        setTitle("Customer Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

 createComponents();
        setVisible(true);
    }




private void createComponents(){
JPanel mainPanel = new JPanel();
mainPanel.setLayout(new BorderLayout(10, 10));
mainPanel.setBorder( BorderFactory.createEmptyBorder(30, 30, 30,30));
JLabel titlelabel = new JLabel("Customer Dashboard ", SwingConstants.CENTER);

   JLabel welcomeLabel = new JLabel( "Welcome, " + user.getUsername(), SwingConstants.CENTER);
   JButton searchVehiclesButton = new JButton("Search Vehicles");
    JButton viewAvailabilityButton = new JButton("View Vehicle Availability");
    JButton updateProfileButton = new JButton("Update Profile");

    searchVehiclesButton.setEnabled(authorizationService.canSearchVehicles(user) );

    viewAvailabilityButton.setEnabled( authorizationService.canViewVehicleAvailability(user));

    updateProfileButton.setEnabled( authorizationService.canUpdateProfile(user));

    JButton logoutButton = new JButton("Logout");

    JPanel centerPanel = new JPanel(new GridLayout(5, 1, 10, 10));

    centerPanel.add(titlelabel);
    centerPanel.add(welcomeLabel);
    centerPanel.add(searchVehiclesButton);
    centerPanel.add(viewAvailabilityButton);
    centerPanel.add(updateProfileButton);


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
