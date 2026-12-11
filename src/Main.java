import repository.UserRepository;
import repository.VehicleRepository;
import service.AuthService;
import service.AuthorizationService;
import service.UserService;
import service.VehicleAvailabilityService;
import service.VehicleSearchService;
import ui.LoginFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserRepository userRepository = new UserRepository();
            UserService userService = new UserService(userRepository);

            AuthService authService = new AuthService(userService);
            AuthorizationService authorizationService = new AuthorizationService();

            VehicleRepository vehicleRepository = new VehicleRepository();
            VehicleSearchService vehicleSearchService = new VehicleSearchService(vehicleRepository);
            VehicleAvailabilityService vehicleAvailabilityService = new VehicleAvailabilityService(vehicleRepository,
                    authorizationService);

            new LoginFrame(
                    authService,
                    authorizationService,
                    vehicleRepository,
                    vehicleSearchService,
                    vehicleAvailabilityService);
        });
    }
}