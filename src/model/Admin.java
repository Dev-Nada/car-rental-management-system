package model;

import repository.UserRepository;

public class Admin extends User {
    private UserRepository userRepository;

    public void viewUsers() {
        for (User user : userRepository.getAll()) {
            System.out.println("User ID:" + user.getUserid());
            System.out.println("User Name:" + user.getUsername());
            System.out.println("Role:" + user.getRole());
        }

    }

    public void removeUser(int userid) {
        userRepository.deleteUser(userid);

    }

    public void addEmployee(Employee employee) {
        userRepository.addUser(employee);

    }

    public Admin(String username, int userid, String password, String role, UserRepository userRepository) {

        super(username, userid, password, role);
        this.userRepository = userRepository;
    }

}
