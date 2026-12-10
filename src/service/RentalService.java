package service;

import model.Customer;
import model.Rental;
import model.RentalStatus;
import model.User;
import model.Vehicle;
import model.VehicleStatus;
import repository.RentalRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentalService {
    private final RentalRepository rentalRepository;
    private final AuthorizationService authorizationService;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
        this.authorizationService = new AuthorizationService();
    }

    public RentalService(RentalRepository rentalRepository, AuthorizationService authorizationService) {
        this.rentalRepository = rentalRepository;
        this.authorizationService = (authorizationService != null)
                ? authorizationService
                : new AuthorizationService();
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
        if (vehicle.getVehicleStatus() != VehicleStatus.Available) {
            return false;
        }
        if (rentalRepository == null || vehicle.getId() == null) {
            return true;
        }

        for (Rental existing : rentalRepository.getAll()) {
            if (existing == null || existing.getVehicle() == null) {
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
                return false;
            }
        }
        return true;
    }

    public Rental createRental(String rentalId,
                               Customer customer,
                               Vehicle vehicle,
                               LocalDate startDate,
                               LocalDate expectedReturnDate) {
        if (rentalId == null || rentalId.trim().isEmpty()) {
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
                totalCost
        );
        rental.setStatus(RentalStatus.Active);

        vehicle.setVehicleStatus(VehicleStatus.Rented);

        if (rentalRepository != null) {
            rentalRepository.save(rental);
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
        if (rental == null) {
            return false;
        }

        rental.setActualReturnDate(actualReturnDate);
        rental.setStatus(RentalStatus.Completed);

        if (rental.getStartDate() != null) {
            long actualDays = ChronoUnit.DAYS.between(rental.getStartDate(), actualReturnDate);
            if (actualDays <= 0) {
                actualDays = 1;
            }
            rental.setTotalCost(actualDays * rental.getDailyPrice());
        }

        if (rental.getVehicle() != null) {
            rental.getVehicle().setVehicleStatus(VehicleStatus.Available);
        }

        return rentalRepository.update(rental);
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
}
