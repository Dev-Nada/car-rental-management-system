package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Rental;
import model.RentalReport;
import model.RentalStatus;
import model.RevenueReport;
import model.Vehicle;
import model.VehicleReport;
import model.VehicleStatus;
import model.VehicleType;
import repository.RentalRepository;
import repository.VehicleRepository;

/** Contains report calculations and filtering; it does not create or modify rentals. */
public class ReportService {
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportService(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        if (rentalRepository == null || vehicleRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null.");
        }
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /** Filters by rental start date; both boundary dates are included. */
    public List<RentalReport> getRentalsByDate(LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        List<RentalReport> result = new ArrayList<>();
        for (Rental rental : rentalRepository.getAll()) {
            LocalDate date = rental.getStartDate();
            if (date != null && !date.isBefore(from) && !date.isAfter(to)) {
                result.add(toRentalReport(rental));
            }
        }
        return result;
    }

    public List<RentalReport> getRentalsByCustomer(int customerId) {
        List<RentalReport> result = new ArrayList<>();
        for (Rental rental : rentalRepository.getAll()) {
            if (rental.getCustomer() != null && rental.getCustomer().getUserid() == customerId) {
                result.add(toRentalReport(rental));
            }
        }
        return result;
    }

    public List<RentalReport> getRentalsByVehicle(String vehicleId) {
        List<RentalReport> result = new ArrayList<>();
        if (vehicleId == null || vehicleId.trim().isEmpty()) return result;
        for (Rental rental : rentalRepository.getAll()) {
            if (rental.getVehicle() != null && vehicleId.equals(rental.getVehicle().getId())) {
                result.add(toRentalReport(rental));
            }
        }
        return result;
    }

    public List<VehicleReport> getVehicleReports() {
        List<VehicleReport> result = new ArrayList<>();
        for (Vehicle vehicle : vehicleRepository.getAll()) {
            VehicleType type = vehicle.getVehicleType();
            VehicleStatus status = vehicle.getVehicleStatus();
            String displayStatus = status == VehicleStatus.Maintenance ? "Unavailable"
                    : (status == null ? "Unknown" : status.name());
            result.add(new VehicleReport(vehicle.getId(), vehicle.getBrand(), vehicle.getModel(),
                    type == null ? "Not specified" : type.getTypeName(), displayStatus));
        }
        return result;
    }

    /** Revenue includes Completed rentals whose start date falls within the selected period. */
    public RevenueReport getRevenueReport(LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        int count = 0;
        double revenue = 0.0;
        for (Rental rental : rentalRepository.getAll()) {
            LocalDate date = rental.getStartDate();
            if (rental.getStatus() == RentalStatus.Completed && date != null
                    && !date.isBefore(from) && !date.isAfter(to)) {
                count++;
                revenue += rental.getTotalCost();
            }
        }
        return new RevenueReport(from, to, count, revenue);
    }

    private RentalReport toRentalReport(Rental rental) {
        String customerName = rental.getCustomer() == null ? "Unknown customer"
                : rental.getCustomer().getUsername();
        Vehicle vehicle = rental.getVehicle();
        String vehicleDescription = vehicle == null ? "Unknown vehicle"
                : vehicle.getId() + " - " + vehicle.getBrand() + " " + vehicle.getModel();
        String status = rental.getStatus() == null ? "Unknown" : rental.getStatus().name();
        return new RentalReport(rental.getRentalId(), customerName, vehicleDescription,
                rental.getStartDate(), rental.getExpectedReturnDate(), rental.getActualReturnDate(),
                status, rental.getTotalCost());
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) throw new IllegalArgumentException("Both dates are required.");
        if (from.isAfter(to)) throw new IllegalArgumentException("From date must be before or equal to To date.");
    }
}
