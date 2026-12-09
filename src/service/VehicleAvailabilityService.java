package service;

import model.User;
import model.Vehicle;
import model.VehicleStatus;
import repository.VehicleRepository;

public class VehicleAvailabilityService {
    private final VehicleRepository vehicleRepository;
    private final AuthorizationService authorizationService;

    public VehicleAvailabilityService(VehicleRepository vehicleRepository,
            AuthorizationService authorizationService) {
        this.vehicleRepository = vehicleRepository;
        this.authorizationService = authorizationService;
    }

    public VehicleStatus getStatus(String vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found.");
        }
        return vehicle.getVehicleStatus();
    }

    public boolean isAvailable(String vehicleId) {
        return getStatus(vehicleId) == VehicleStatus.Available;
    }

    public void updateStatus(String vehicleId, VehicleStatus newStatus, User currentUser) {
        if (authorizationService == null || !authorizationService.canUpdateVehicleStatus(currentUser)) {
            throw new SecurityException("Unauthorized: Only authorized employees can update vehicle status.");
        }

        if (newStatus == null) {
            throw new IllegalArgumentException("New status cannot be null.");
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found.");
        }

        VehicleStatus currentStatus = vehicle.getVehicleStatus();

        if (currentStatus == VehicleStatus.Rented) {
            throw new IllegalStateException(
                    "Cannot manually change status of a rented vehicle. Return process handles it.");
        }

        if (newStatus == VehicleStatus.Rented) {
            throw new IllegalArgumentException("Use rental creation to set status to Rented.");
        }

        vehicle.setVehicleStatus(newStatus);
        vehicleRepository.update(vehicle);
    }

}
