
package ui;

import model.User;
import model.Employee;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class UpdateProfilePanel extends JPanel {

    private final User user;
    private final AuthService authService;
    private final JLabel welcomeLabel;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public UpdateProfilePanel(
            User user,
            AuthService authService,
            JLabel welcomeLabel) {

        this.user = user;
        this.authService = authService;
        this.welcomeLabel = welcomeLabel;

        createComponents();
    }

    private void createComponents() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));

        JLabel title = new JLabel("Update Profile", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));

        usernameField = new JTextField(user.getUsername());
        passwordField = new JPasswordField(user.getPassword());

        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        JButton saveButton = new JButton("Save Changes");

        saveButton.addActionListener(e -> saveProfile());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(saveButton);

        add(title, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void saveProfile() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isBlank()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        User updatedUser;

        if (user instanceof Employee) {

            Employee employee = (Employee) user;

            updatedUser = new Employee(
                    username,
                    user.getUserid(),
                    password,
                    user.getRole(),
                    employee.getSalary(),
                    employee.getHireDate(),
                    employee.getBirthDate()
            );

        } else {

            updatedUser = new User(
                    username,
                    user.getUserid(),
                    password,
                    user.getRole()
            );
        }

        authService.updateUser(user.getUserid(), updatedUser);

        welcomeLabel.setText("Welcome, " + username);

        JOptionPane.showMessageDialog(this, "Profile updated successfully!");
    }
}
