package service;

import model.User;
import java.util.*;

public class AuthService {

    private User currentUser;
    private UserService userService;

    public User login(String username, String password) {
        this.currentUser = null;

        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return null;
        }

        List<User> users = userService.getAllUsers();

        for (User u : users) {
            if (u == null || u.getUsername() == null || u.getPassword() == null) {
                continue;
            }

            if (username.equals(u.getUsername()) && password.equals(u.getPassword())) {
                this.currentUser = u;

                return u;
            }
        }

        return null;

    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    public boolean isAuthenticated() {
        return this.currentUser != null;
    }

    public String getCurrentUserRole() {

        if (currentUser == null) {
            return null;
        }

        return currentUser.getRole();
    }

    public AuthService(UserService userService) {
        this.userService = userService;
        this.currentUser = null;
    }

    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    public void updateUser(int userid, User updatedUser) {
        userService.updateUser(userid, updatedUser);
    }

    public void addUser(User user) {
        userService.addUser(user);
    }

    public void deleteUser(int userid) {
        userService.deleteUser(userid);
    }
}
