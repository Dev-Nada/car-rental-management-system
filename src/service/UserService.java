package service;
import repository.*;
import model.*;

import java.util.ArrayList;

public class UserService {


    public User findUser (String username){
       ArrayList<String> users = FileManager.readAllLines("users.txt");
           for( String line : users){
           //split(","): "Ahmed,123,Admin" بتقسّم السطر عند كل فاصلة ، فمثلًا  بتبقى 3 أجزاء.
            String [] data= line.split(",");

           if( data.length == 3 && data[0].equals(username)){
           // return new User(data[0], data[1], data[2]);
           if(data[2].equals("Admin") ){
            return new Admin(data[0], data[1]);
           } else if( data[2].equals("Employee")) {
            return new Employee(data[0], data[1]);
        } else if(data[2].equals("Customer") ){
            return new Customer(data[0], data[1]);
        }
            
        
        }
                  }
            return null;

                     }


public User authenticateUser ( String username, String password ){
User user = findUser(username);
if ( user != null && user.checkPassword(password)){

    return user;
}
return null;
}


    
public boolean usernameExists ( String username){

    User user = findUser(username);
    return user != null;
}

 
public void addUser( User user){

    if (user == null ||
    user.getUsername() == null ||
    user.getUsername().isBlank() ||
    user.getPassword() == null ||
    user.getPassword().isBlank() ||
    user.getRole() == null ||
    (!user.getRole().equals("Admin") &&
     !user.getRole().equals("Employee") &&
     !user.getRole().equals("Customer"))) {

    System.out.println("Invalid user data!");
    return;
}

    if( usernameExists(user.getUsername())){
System.out.println("username already exists! ");
return;
    }

String data = user.getUsername() + "," + user.getPassword()+","+ user.getRole();
FileManager.appendFile("users.txt", data);

}


}
