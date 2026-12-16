package service;

import model.Customer;
import model.Rental;
import model.RentalStatus;
import model.User;
import model.Vehicle;
import model.VehicleStatus;
import repository.RentalRepository;
import repository.UserRepository;
import repository.VehicleRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentalService {
    private final RentalRepository rentalRepository;
    private final AuthorizationService authorizationService;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public RentalService(RentalRepository rentalRepository) {
        this(rentalRepository, new AuthorizationService(), null, null);
    }

    public RentalService(RentalRepository rentalRepository, AuthorizationService authorizationService) {
        this(rentalRepository, authorizationService, null, null);
    }

    public RentalService(RentalRepository rentalRepository,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository) {
        this(rentalRepository, authorizationService, vehicleRepository, null);
    }

    public RentalService(RentalRepository rentalRepository,
            AuthorizationService authorizationService,
            VehicleRepository vehicleRepository,
            UserRepository userRepository) {
        this.rentalRepository = rentalRepository;
        this.authorizationService = (authorizationService != null)
                ? authorizationService
                : new AuthorizationService();
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    private void persistVehicleStatus(Vehicle vehicle) {
        if (vehicleRepository != null && vehicle != null) {
            vehicleRepository.update(vehicle);
        }
    }

    public double calculateCost(Vehicle vehicle, LocalDate startDate, LocalDate expectedReturnDate) {
        if (vehicle == null || startDate == null || expectedReturnDate == null) {
            throw new IllegalArgumentException("Vehicle and rental dates are required.");
        }
        if (!expectedReturnDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Expected return date must be after start date.");
        }
        if (vehicle.getDailyPrice() <= 0 || !Double.isFinite(vehicle.getDailyPrice())) {
            throw new IllegalArgumentException("Invalid vehicle daily price.");
        }

        long days = ChronoUnit.DAYS.between(startDate, expectedReturnDate);
        return days * vehicle.getDailyPrice();
    }

    public boolean isAvailable(Vehicle vehicle, LocalDate startDate, LocalDate expectedReturnDate) {
        if (vehicle == null || startDate == null || expectedReturnDate == null) {
            return false;
        }
        if (!expectedReturnDate.isAfter(startDate)) {
            return false;
        }
        if (vehicle.getVehicleStatus() == VehicleStatus.Maintenance) {
            return false;
        }
        return !hasOverlap(vehicle, startDate, expectedReturnDate, null);
    }

    private boolean hasOverlap(Vehicle vehicle, LocalDate startDate,
            LocalDate expectedReturnDate, String ignoredRentalId) {
        if (rentalRepository == null || vehicle.getId() == null) {
            return false;
        }

        for (Rental existing : rentalRepository.getAll()) {
            if (existing == null || existing.getVehicle() == null) {
                continue;
            }
            if (existing.getRentalId().equals(ignoredRentalId)) {
                continue;
            }
            if (!vehicle.getId().equals(existing.getVehicle().getId())) {
                continue;
            }
            if (existing.getStatus() == RentalStatus.Cancelled || existing.getStatus() == RentalStatus.Completed) {
                continue;
            }
            if (existing.getActualReturnDate() != null) {
                continue;
            }
            if (existing.getStartDate() == null || existing.getExpectedReturnDate() == null) {
                continue;
            }

            boolean overlaps = !startDate.isAfter(existing.getExpectedReturnDate())
                    && !expectedReturnDate.isBefore(existing.getStartDate());
            if (overlaps) {
                return true;
            }
        }
        return false;
    }

    private void releaseVehicle(Vehicle vehicle) {
        if (vehicle == null || vehicle.getVehicleStatus() == VehicleStatus.Maintenance) {
            return;
        }
        VehicleStatus status = VehicleStatus.Available;
        for (Rental other : rentalRepository.getAll()) {
            if (other.getStatus() == RentalStatus.Active && other.getVehicle() != null
                    && vehicle.getId().equals(other.getVehicle().getId())) {
                status = VehicleStatus.Rented;
                break;
            }
        }
        vehicle.setVehicleStatus(status);
        persistVehicleStatus(vehicle);
    }

    public Rental createRental(String rentalId,
            Customer customer,
            Vehicle vehicle,
            LocalDate startDate,
            LocalDate expectedReturnDate) {
        if (rentalId == null || rentalId.trim().isEmpty() || rentalId.contains("|")) {
            return null;
        }
        if (customer == null || vehicle == null) {
            return null;
        }
        if (startDate == null || expectedReturnDate == null || !expectedReturnDate.isAfter(startDate)) {
            return null;
        }
        if (!isAvailable(vehicle, startDate, expectedReturnDate)) {
            return null;
        }
        if (rentalRepository != null && rentalRepository.findById(rentalId.trim()) != null) {
            return null;
        }

        double dailyPrice = vehicle.getDailyPrice();
        double totalCost = calculateCost(vehicle, startDate, expectedReturnDate);

        Rental rental = new Rental(
                rentalId.trim(),
                customer,
                vehicle,
                startDate,
                expectedReturnDate,
                dailyPrice,
                totalCost);
        rental.setStatus(RentalStatus.Active);

        vehicle.setVehicleStatus(VehicleStatus.Rented);
        persistVehicleStatus(vehicle);

        if (rentalRepository != null) {
            rentalRepository.save(rental);
        }

        customer.setNumberOfRentals(customer.getNumberOfRentals() + 1);
        if (userRepository != null) {
            userRepository.updateUser(customer.getUserid(), customer);
        }

        return rental;
    }

    public Rental createRental(User currentUser,
            String rentalId,
            Customer customer,
            Vehicle vehicle,
            LocalDate startDate,
            LocalDate expectedReturnDate) {
        if (authorizationService == null || !authorizationService.canCreateRental(currentUser)) {
            throw new SecurityException("Unauthorized: Only employees can create rentals.");
        }
        return createRental(rentalId, customer, vehicle, startDate, expectedReturnDate);
    }

    public boolean returnVehicle(String rentalId, LocalDate actualReturnDate) {
        if (rentalRepository == null || rentalId == null || actualReturnDate == null) {
            return false;
        }

        Rental rental = rentalRepository.findById(rentalId);
        if (rental == null || rental.getStatus() != RentalStatus.Active
                || rental.getStartDate() == null
                || actualReturnDate.isBefore(rental.getStartDate())) {
            return false;
        }

        rental.setActualReturnDate(actualReturnDate);
        rental.setStatus(RentalStatus.Completed);

        long actualDays = ChronoUnit.DAYS.between(rental.getStartDate(), actualReturnDate);
        rental.setTotalCost(Math.max(actualDays, 1) * rental.getDailyPrice());

        boolean updated = rentalRepository.update(rental);
        releaseVehicle(rental.getVehicle());
        return updated;
    }

    public List<Rental> getAllRentals() {
        if (rentalRepository == null) {
            return new ArrayList<>();
        }
        return rentalRepository.getAll();
    }

    public Rental findRentalById(String rentalId) {
        if (rentalRepository == null) {
            return null;
        }
        return rentalRepository.findById(rentalId);
    }

    public boolean updateRental(String rentalId,
            LocalDate newStartDate,
            LocalDate newExpectedReturnDate) {
        if (rentalId == null || newStartDate == null ||
                newExpectedReturnDate == null ||
                !newExpectedReturnDate.isAfter(newStartDate)) {
            return false;
        }

        Rental rental = rentalRepository.findById(rentalId);
        if (rental == null || rental.getStatus() != RentalStatus.Active ||
                rental.getActualReturnDate() != null) {
            return false;
        }

        if (rental.getVehicle() == null
                || hasOverlap(rental.getVehicle(), newStartDate, newExpectedReturnDate, rentalId)) {
            return false;
        }

        rental.setStartDate(newStartDate);
        rental.setExpectedReturnDate(newExpectedReturnDate);

        double newCost = calculateCost(
                rental.getVehicle(),
                newStartDate,
                newExpectedReturnDate);

        rental.setTotalCost(newCost);

        return rentalRepository.update(rental);
    }

    public boolean cancelRental(String rentalId) {
        if (rentalId == null || rentalRepository == null) {
            return false;
        }

        Rental rental = rentalRepository.findById(rentalId);
        if (rental == null || rental.getStatus() != RentalStatus.Active ||
                rental.getActualReturnDate() != null) {
            return false;
        }

        rental.setStatus(RentalStatus.Cancelled);

        boolean updated = rentalRepository.update(rental);
        releaseVehicle(rental.getVehicle());
        return updated;
    }
}