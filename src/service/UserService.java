package service;

import repository.*;
import model.*;
import java.util.List;

public class UserService {
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void addUser(User user) {
        
        userRepository.addUser(user);
        
    }

    public User searchUser(int userid) {
        User user = userRepository.findById(userid);
        if (user == null) {
            System.out.println("User not exists");
            return null;
        }
        return user;
    }

    public void updateUser(int userid,User updatedUser){

        userRepository.updateUser(userid, updatedUser);
        
    }
    
    public void deleteUser(int userid){
        userRepository.deleteUser(userid);
    }

    public List<User> getAllUsers(){
        return userRepository.getAll();
    }
}

