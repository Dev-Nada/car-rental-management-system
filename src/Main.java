
import repository.UserRepository;
import javax.swing.SwingUtilities;

import service.UserService;
import service.AuthService;
import service.AuthorizationService;
import ui.LoginFrame;

public class Main {

    public static void main(String[] args) {

SwingUtilities.invokeLater(new Runnable() {
    @Override
    public void run() {

        UserRepository userRepository = new UserRepository();

        UserService userService = new UserService(userRepository);

        AuthService authService = new AuthService(userService);

        AuthorizationService authorizationService =
                new AuthorizationService();

        new LoginFrame(authService, authorizationService);
    }
});
       
    }
}
