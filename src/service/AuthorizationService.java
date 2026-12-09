

package service;
import model.*;
public class AuthorizationService {

public boolean isAdmin(User user ){
 return user!= null && user.getRole().equals("Admin");
}

}
