package ui;

import model.*;
import repository.FileManager;
import service.AuthService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ManageUsersPanel extends JPanel {

    private final AuthService authService;
    private DefaultTableModel tableModel;
    private JTable usersTable;

    public ManageUsersPanel(AuthService authService) {
        this.authService = authService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createComponents();
        refreshTable();
    }

    private void createComponents() {

        JLabel title = new JLabel("Manage Users", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        String[] columns = { "ID", "Username", "Role" };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(usersTable);

        JButton addButton = new JButton("Add User");
        JButton updateButton = new JButton("Update User");
        JButton deleteButton = new JButton("Delete User");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> refreshTable());

        JPanel buttonsPanel = new JPanel(new FlowLayout());

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(refreshButton);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (User user : authService.getAllUsers()) {
            tableModel.addRow(new Object[] {
                    user.getUserid(),
                    user.getUsername(),
                    user.getRole()
            });
        }
    }

    private void addUser() {

        try {
            String idText = ask("Enter User ID:");
            if (idText == null)
                return;

            String username = ask("Enter Username:");
            if (username == null)
                return;

            String password = ask("Enter Password:");
            if (password == null)
                return;

            String[] roles = { "Admin", "Employee", "Customer" };

            String role = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose User Role:",
                    "Add User",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    roles,
                    roles[0]);

            if (role == null)
                return;

            int id = Integer.parseInt(idText.trim());

            if (username.isBlank() || password.isBlank()) {
                JOptionPane.showMessageDialog(this, "Username and password are required.");
                return;
            }
            for (User user : authService.getAllUsers()) {
                if (user.getUserid() == id || user.getUsername().equals(username)) {
                    JOptionPane.showMessageDialog(this, "User ID or username already exists.");
                    return;
                }
            }

            User newUser;

            if (role.equals("Employee")) {

                String salaryText = ask("Enter Salary:");
                if (salaryText == null)
                    return;

                String hireDateText = ask("Hire Date (yyyy-MM-dd):");
                if (hireDateText == null)
                    return;

                String birthDateText = ask("Birth Date (yyyy-MM-dd):");
                if (birthDateText == null)
                    return;

                newUser = new Employee(
                        username, id, password, role,
                        Double.parseDouble(salaryText),
                        LocalDate.parse(hireDateText),
                        LocalDate.parse(birthDateText));

            } else if (role.equals("Customer")) {

                String phone = ask("Enter Phone Number:");
                if (phone == null)
                    return;

                String address = ask("Enter Address:");
                if (address == null)
                    return;

                String license = ask("Enter Driving License:");
                if (license == null)
                    return;

                newUser = new Customer(
                        username, id, password, role,
                        phone, address, license, 0);

            } else {

                newUser = new User(username, id, password, role);
            }

            authService.addUser(newUser);
            refreshTable();

            JOptionPane.showMessageDialog(this, "User added.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid data! Please check your inputs.\n"
                            + "Dates must use yyyy-MM-dd format.");
        }
    }

    private void updateUser() {

        int row = usersTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        User oldUser = null;

        for (User user : authService.getAllUsers()) {
            if (user.getUserid() == id) {
                oldUser = user;
                break;
            }
        }

        if (oldUser == null)
            return;

        try {
            String username = ask("Username:", oldUser.getUsername());
            if (username == null)
                return;

            String password = ask("Password:", oldUser.getPassword());
            if (password == null)
                return;

            User updatedUser;

            if (oldUser instanceof Employee) {

                Employee employee = (Employee) oldUser;

                String salary = ask("Salary:", String.valueOf(employee.getSalary()));
                if (salary == null)
                    return;

                String hireDate = ask("Hire Date:", employee.getHireDate().toString());
                if (hireDate == null)
                    return;

                String birthDate = ask("Birth Date:", employee.getBirthDate().toString());
                if (birthDate == null)
                    return;

                updatedUser = new Employee(
                        username, id, password, "Employee",
                        Double.parseDouble(salary),
                        LocalDate.parse(hireDate),
                        LocalDate.parse(birthDate));

            } else if (oldUser instanceof Customer) {

                Customer customer = (Customer) oldUser;

                String phone = ask("Phone Number:", customer.getPhoneNumber());
                if (phone == null)
                    return;

                String address = ask("Address:", customer.getAddress());
                if (address == null)
                    return;

                String license = ask("Driving License:", customer.getDrivingLicense());
                if (license == null)
                    return;

                updatedUser = new Customer(
                        username, id, password, "Customer",
                        phone, address, license,
                        customer.getNumberOfRentals());

            } else {

                updatedUser = new User(username, id, password, "Admin");
            }

            authService.updateUser(id, updatedUser);
            refreshTable();

            JOptionPane.showMessageDialog(this, "User updated successfully.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid data! Please check your inputs.");
        }
    }

    private void deleteUser() {

        int row = usersTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        if (hasRentals(id)) {
            JOptionPane.showMessageDialog(this, "Cannot delete a user who has rental records.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this user?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            authService.deleteUser(id);
            refreshTable();

            JOptionPane.showMessageDialog(this, "User deleted.");
        }
    }

    private boolean hasRentals(int userId) {
        if (!FileManager.fileExists("rentals.txt")) {
            return false;
        }
        for (String line : FileManager.readAllLines("rentals.txt")) {
            String[] p = line.split("\\|");
            if (p.length > 1 && p[1].trim().equals(String.valueOf(userId))) {
                return true;
            }
        }
        return false;
    }

    private String ask(String message) {
        return JOptionPane.showInputDialog(this, message);
    }

    private String ask(String message, String initialValue) {
        return (String) JOptionPane.showInputDialog(
                this, message, "User Information",
                JOptionPane.QUESTION_MESSAGE, null, null, initialValue);
    }
}