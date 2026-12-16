import repository.UserRepository;
import repository.VehicleRepository;
import repository.RentalRepository;

import javax.swing.SwingUtilities;
import service.RentalService;
import service.UserService;
import service.VehicleService;
import service.VehicleSearchService;
import service.VehicleAvailabilityService;
import service.AuthService;
import service.AuthorizationService;
import service.ReportService;

import ui.LoginFrame;

public class Main {

        public static void main(String[] args) {

                SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {

                                UserRepository userRepository = new UserRepository();
                                VehicleRepository vehicleRepository = new VehicleRepository();

                                RentalRepository rentalRepository = new RentalRepository(vehicleRepository,
                                                userRepository);

                                UserService userService = new UserService(userRepository);

                                AuthService authService = new AuthService(userService);

                                AuthorizationService authorizationService = new AuthorizationService();

                                VehicleService vehicleService = new VehicleService(vehicleRepository);

                                VehicleSearchService vehicleSearchService = new VehicleSearchService(vehicleRepository);

                                VehicleAvailabilityService vehicleAvailabilityService = new VehicleAvailabilityService(
                                                vehicleRepository,
                                                authorizationService);

                                ReportService reportService = new ReportService(rentalRepository, vehicleRepository);

                                RentalService rentalService = new RentalService(rentalRepository, authorizationService,
                                                vehicleRepository, userRepository);

                                new LoginFrame(
                                                authService,
                                                authorizationService,
                                                vehicleRepository,
                                                vehicleSearchService,
                                                vehicleAvailabilityService,
                                                vehicleService,
                                                reportService,
                                                rentalService);
                        }
                });
        }
}