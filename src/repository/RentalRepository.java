package repository;

import model.Customer;
import model.Rental;
import model.RentalStatus;
import model.User;
import model.Vehicle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalRepository {
    private static final String RENTALS_FILE_NAME = "rentals.txt";

    private final ArrayList<Rental> rentals = new ArrayList<>();
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public RentalRepository() {
        this.vehicleRepository = null;
        this.userRepository = null;
        loadData();
    }

    public RentalRepository(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = null;
        loadData();
    }

    public RentalRepository(VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        loadData();
    }

    public List<Rental> getAll() {
        return new ArrayList<>(rentals);
    }

    public Rental findById(String rentalId) {
        if (rentalId == null || rentalId.trim().isEmpty()) {
            return null;
        }
        for (Rental rental : rentals) {
            if (rentalId.equals(rental.getRentalId())) {
                return rental;
            }
        }
        return null;
    }

    public boolean save(Rental rental) {
        if (rental == null || rental.getRentalId() == null || rental.getRentalId().trim().isEmpty()) {
            return false;
        }
        if (findById(rental.getRentalId()) != null) {
            return false;
        }
        if (rental.getStatus() == null) {
            rental.setStatus(RentalStatus.Active);
        }
        rentals.add(rental);
        saveRentals();
        return true;
    }

    public boolean update(Rental updatedRental) {
        if (updatedRental == null || updatedRental.getRentalId() == null) {
            return false;
        }
        if (updatedRental.getStatus() == null) {
            updatedRental.setStatus(
                    updatedRental.getActualReturnDate() != null
                            ? RentalStatus.Completed
                            : RentalStatus.Active
            );
        }

        for (int i = 0; i < rentals.size(); i++) {
            if (updatedRental.getRentalId().equals(rentals.get(i).getRentalId())) {
                rentals.set(i, updatedRental);
                saveRentals();
                return true;
            }
        }
        return false;
    }

    private void loadData() {
        rentals.clear();
        if (!FileManager.fileExists(RENTALS_FILE_NAME)) {
            return;
        }

        ArrayList<String> lines = FileManager.readAllLines(RENTALS_FILE_NAME);
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            Rental rental = fromFileLine(line);
            if (rental != null) {
                rentals.add(rental);
            }
        }
    }

    private void saveRentals() {
        if (!FileManager.fileExists(RENTALS_FILE_NAME)) {
            FileManager.createFile(RENTALS_FILE_NAME);
        }

        StringBuilder sb = new StringBuilder();
        for (Rental rental : rentals) {
            sb.append(toFileLine(rental)).append("\n");
        }
        FileManager.writeFile(RENTALS_FILE_NAME, sb.toString());
    }

    private String toFileLine(Rental rental) {
        String customerId = (rental.getCustomer() != null)
                ? String.valueOf(rental.getCustomer().getUserid())
                : "";
        String vehicleId = (rental.getVehicle() != null && rental.getVehicle().getId() != null)
                ? rental.getVehicle().getId()
                : "";
        String actualReturn = (rental.getActualReturnDate() != null)
                ? rental.getActualReturnDate().toString()
                : "null";
        RentalStatus status = (rental.getStatus() != null)
                ? rental.getStatus()
                : (rental.getActualReturnDate() != null ? RentalStatus.Completed : RentalStatus.Active);

        return rental.getRentalId() + "|"
                + customerId + "|"
                + vehicleId + "|"
                + rental.getStartDate() + "|"
                + rental.getExpectedReturnDate() + "|"
                + actualReturn + "|"
                + rental.getDailyPrice() + "|"
                + rental.getTotalCost() + "|"
                + status.name();
    }

    private Rental fromFileLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length < 8) {
            return null;
        }

        try {
            String rentalId = parts[0].trim();
            String customerIdStr = parts[1].trim();
            String vehicleId = parts[2].trim();
            LocalDate startDate = LocalDate.parse(parts[3].trim());
            LocalDate expectedReturnDate = LocalDate.parse(parts[4].trim());
            LocalDate actualReturnDate = ("null".equalsIgnoreCase(parts[5].trim()) || parts[5].trim().isEmpty())
                    ? null
                    : LocalDate.parse(parts[5].trim());
            double dailyPrice = Double.parseDouble(parts[6].trim());
            double totalCost = Double.parseDouble(parts[7].trim());

            RentalStatus status;
            if (parts.length >= 9 && !parts[8].trim().isEmpty()) {
                status = RentalStatus.valueOf(parts[8].trim());
            } else {
                status = (actualReturnDate != null) ? RentalStatus.Completed : RentalStatus.Active;
            }

            Customer customer = null;
            if (userRepository != null && !customerIdStr.isEmpty()) {
                User user = userRepository.findById(Integer.parseInt(customerIdStr));
                if (user instanceof Customer) {
                    customer = (Customer) user;
                }
            }

            Vehicle vehicle = (vehicleRepository != null && !vehicleId.isEmpty())
                    ? vehicleRepository.findById(vehicleId)
                    : null;

            Rental rental = new Rental(
                    rentalId,
                    customer,
                    vehicle,
                    startDate,
                    expectedReturnDate,
                    dailyPrice,
                    totalCost
            );
            rental.setActualReturnDate(actualReturnDate);
            rental.setStatus(status);
            return rental;
        } catch (Exception e) {
            return null;
        }
    }
}
