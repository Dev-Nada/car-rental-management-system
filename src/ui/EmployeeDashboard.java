package ui;

import model.User;
import service.AuthService;
import service.AuthorizationService;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.*;
import java.awt.*;
public class EmployeeDashboard extends JFrame {

    private User user;
    private AuthService authService;
    private AuthorizationService authorizationService;

    public EmployeeDashboard(User user,  AuthService authService,
         AuthorizationService authorizationService) {
        this.user = user;
        this.authService = authService;
        this.authorizationService = authorizationService;

        setTitle("Employee Dashboard");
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


    JLabel titleLabel = new JLabel( "Employee Dashboard",SwingConstants.CENTER );

    JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername(), SwingConstants.CENTER);

    JButton searchVehiclesButton = new JButton("Search Vehicles");
    JButton viewAvailabilityButton = new JButton("View Vehicle Availability");
    JButton createRentalButton = new JButton("Create Rental");
    JButton modifyRentalButton = new JButton("Modify / Cancel Rental");
    JButton returnVehicleButton = new JButton("Return Vehicle");
    JButton updateStatusButton = new JButton("Update Vehicle Status");

    searchVehiclesButton.setEnabled( authorizationService.canSearchVehicles(user));

   viewAvailabilityButton.setEnabled(authorizationService.canViewVehicleAvailability(user));

   createRentalButton.setEnabled(authorizationService.canCreateRental(user));

   modifyRentalButton.setEnabled(authorizationService.canModifyOrCancelRental(user));

    returnVehicleButton.setEnabled(authorizationService.canReturnVehicle(user));

    updateStatusButton.setEnabled( authorizationService.canUpdateVehicleStatus(user));


JButton logoutButton = new JButton("Logout");
JPanel centerPanel = new JPanel(new GridLayout(8, 1, 10, 10));


    centerPanel.add(titleLabel);
    centerPanel.add(welcomeLabel);
    centerPanel.add(searchVehiclesButton);
    centerPanel.add(viewAvailabilityButton);
    centerPanel.add(createRentalButton);
    centerPanel.add(modifyRentalButton);
    centerPanel.add(returnVehicleButton);
    centerPanel.add(updateStatusButton);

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
