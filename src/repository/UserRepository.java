package repository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import model.User;
import model.Employee;
import model.Customer;

public class UserRepository {
    private ArrayList<User> users = new ArrayList<>();
    private String usersfile = "data/users.txt";

    public UserRepository() {
        loadData();
    }

    public List<User> getAll() {
        return users;
    }

    public User findById(int userid) {
        for (User user : users) {
            if (userid == user.getUserid()) {
                return user;
            }
        }
        return null;
    }

    public void loadData() {
        users.clear();
        File file = new File(usersfile);
        if (!file.exists()) {
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);
                for (int i = 0; i < data.length; i++) {
                    data[i] = data[i].trim().replace("%2C", ",").replace("%25", "%");
                }

                try {
                    if (data.length == 7) {
                        users.add(new Employee(
                                data[1],
                                Integer.parseInt(data[0]),
                                data[2],
                                data[3],
                                Double.parseDouble(data[4]),
                                LocalDate.parse(data[5]),
                                LocalDate.parse(data[6])));
                    } else if (data.length == 8) {
                        users.add(new Customer(
                                data[1],
                                Integer.parseInt(data[0]),
                                data[2],
                                data[3],
                                data[4],
                                data[5],
                                data[6],
                                Integer.parseInt(data[7])));
                    } else if (data.length == 4) {
                        users.add(new User(
                                data[1],
                                Integer.parseInt(data[0]),
                                data[2],
                                data[3]));
                    }
                } catch (NumberFormatException | DateTimeParseException | IndexOutOfBoundsException e) {
                    System.out.println("Skipping invalid user record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Users file not found.");
        }
    }

    public void saveData() {
        File file = new File(usersfile);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(file)) {
            for (User user : users) {
                if (user instanceof Employee) {
                    Employee employee = (Employee) user;
                    writer.println(user.getUserid() + ","
                            + encode(user.getUsername()) + ","
                            + encode(user.getPassword()) + ","
                            + user.getRole() + ","
                            + employee.getSalary() + ","
                            + employee.getHireDate() + ","
                            + employee.getBirthDate());
                } else if (user instanceof Customer) {
                    Customer customer = (Customer) user;
                    writer.println(user.getUserid() + ","
                            + encode(user.getUsername()) + ","
                            + encode(user.getPassword()) + ","
                            + user.getRole() + ","
                            + encode(customer.getPhoneNumber()) + ","
                            + encode(customer.getAddress()) + ","
                            + encode(customer.getDrivingLicense()) + ","
                            + customer.getNumberOfRentals());
                } else {
                    writer.println(user.getUserid() + ","
                            + encode(user.getUsername()) + ","
                            + encode(user.getPassword()) + ","
                            + user.getRole());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error saving users.");
        }
    }

    private String encode(String value) {
        return value == null ? "" : value.replace("%", "%25").replace(",", "%2C");
    }

    public void addUser(User user) {
        if (user == null) {
            System.out.println("User cannot be null");
            return;
        }
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()
                || user.getRole() == null || user.getRole().isBlank()) {
            System.out.println("All user data is required");
            return;
        }
        if (findById(user.getUserid()) != null) {
            System.out.println("User ID already exists");
            return;
        }
        users.add(user);
        saveData();
    }

    public void deleteUser(int userid) {
        User user = findById(userid);
        if (user != null) {
            users.remove(user);
            saveData();
        } else {
            System.out.println("User not found");
        }
    }

    public void updateUser(int userid, User updatedUser) {
        if (updatedUser == null) {
            System.out.println("Updated user cannot be null");
            return;
        }

        User user = findById(userid);

        if (user == null) {
            System.out.println("User not found");
            return;
        }
        if (user.getClass() != updatedUser.getClass()) {
            System.out.println("User type mismatch");
            return;
        }

        user.setUsername(updatedUser.getUsername());
        user.setPassword(updatedUser.getPassword());
        user.setRole(updatedUser.getRole());

        if (user instanceof Employee && updatedUser instanceof Employee) {
            Employee employee = (Employee) user;
            Employee updatedEmployee = (Employee) updatedUser;

            employee.setSalary(updatedEmployee.getSalary());
            employee.setHireDate(updatedEmployee.getHireDate());
            employee.setBirthDate(updatedEmployee.getBirthDate());
        } else if (user instanceof Customer && updatedUser instanceof Customer) {
            Customer customer = (Customer) user;
            Customer updatedCustomer = (Customer) updatedUser;

            customer.setPhoneNumber(updatedCustomer.getPhoneNumber());
            customer.setAddress(updatedCustomer.getAddress());
            customer.setDrivingLicense(updatedCustomer.getDrivingLicense());
            customer.setNumberOfRentals(updatedCustomer.getNumberOfRentals());
        }

        saveData();
        System.out.println("User updated successfully");
    }
}