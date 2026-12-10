package service;

import model.Customer;
import model.Rental;
import model.Vehicle;
import model.VehicleStatus;
import repository.RentalRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentalService {
    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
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
        if (startDate == null || expectedReturnDate == null || expectedReturnDate.isBefore(startDate)) {
            return null;
        }
        if (vehicle.getVehicleStatus() != VehicleStatus.Available) {
            return null;
        }
        if (rentalRepository != null && rentalRepository.findById(rentalId) != null) {
            return null;
        }

        long days = ChronoUnit.DAYS.between(startDate, expectedReturnDate);
        if (days <= 0) {
            days = 1;
        }

        double dailyPrice = vehicle.getDailyPrice();
        double totalCost = days * dailyPrice;

        Rental rental = new Rental(
                rentalId,
                customer,
                vehicle,
                startDate,
                expectedReturnDate,
                dailyPrice,
                totalCost
        );

        vehicle.setVehicleStatus(VehicleStatus.Rented);

        if (rentalRepository != null) {
            rentalRepository.save(rental);
        }
        return rental;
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
