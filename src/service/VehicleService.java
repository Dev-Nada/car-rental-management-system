package service;

import model.*;
import repository.FileManager;
import repository.VehicleRepository;
import java.util.*;

public class VehicleService {
    private final VehicleRepository repository;

    public VehicleService(VehicleRepository repository) {
        this.repository = repository;
    }

    public void addVehicle(Vehicle v) {
        if (repository.findById(v.getId()) != null)
            throw new IllegalArgumentException("Vehicle ID already exists.");
        checkVehicle(v);
        v.setVehicleStatus(VehicleStatus.Available);
        repository.save(v);
    }

    public void updateVehicle(Vehicle v) {
        Vehicle old = repository.findById(v.getId());
        if (old == null)
            throw new IllegalArgumentException("Vehicle not found.");
        checkVehicle(v);
        v.setVehicleStatus(old.getVehicleStatus());
        repository.update(v);
    }

    public void deleteVehicle(String id) {
        Vehicle v = repository.findById(id);
        if (v == null || v.getVehicleStatus() == VehicleStatus.Rented)
            throw new IllegalArgumentException("Cannot delete vehicle.");
        if (hasRentals(id))
            throw new IllegalArgumentException("Cannot delete a vehicle that has rental records.");
        repository.delete(id);
    }

    private boolean hasRentals(String vehicleId) {
        if (!FileManager.fileExists("rentals.txt"))
            return false;
        for (String line : FileManager.readAllLines("rentals.txt")) {
            String[] p = line.split("\\|");
            if (p.length > 2 && p[2].trim().equals(vehicleId))
                return true;
        }
        return false;
    }

    public List<Vehicle> getAllVehicles() {
        return repository.getAll();
    }

    public List<Vehicle> searchVehicles(String keyword) {
        ArrayList<Vehicle> result = new ArrayList<>();
        keyword = keyword.toLowerCase().trim();
        for (Vehicle v : repository.getAll()) {
            if (v.getId().toLowerCase().contains(keyword)
                    || v.getBrand().toLowerCase().contains(keyword)
                    || v.getModel().toLowerCase().contains(keyword))
                result.add(v);
        }
        return result;
    }

    public List<VehicleType> getAllTypes() {
        return repository.getAllTypes();
    }

    public void addVehicleType(VehicleType t) {
        checkText(t.getTypeId());
        checkText(t.getTypeName());
        if (repository.findTypeById(t.getTypeId()) != null)
            throw new IllegalArgumentException("Type ID already exists.");
        repository.saveType(t);
    }

    public void updateVehicleType(VehicleType t) {
        checkText(t.getTypeName());
        if (repository.findTypeById(t.getTypeId()) == null)
            throw new IllegalArgumentException("Type not found.");
        repository.updateType(t);
    }

    public void deleteVehicleType(String id) {
        for (Vehicle v : repository.getAll())
            if (v.getVehicleType() != null && v.getVehicleType().getTypeId().equals(id))
                throw new IllegalArgumentException("Type is in use.");
        repository.deleteType(id);
    }

    private void checkVehicle(Vehicle v) {
        checkText(v.getId());
        checkText(v.getBrand());
        checkText(v.getModel());
        if (v.getYear() <= 0 || !(v.getDailyPrice() > 0)
                || !Double.isFinite(v.getDailyPrice()))
            throw new IllegalArgumentException("Invalid year or price.");
        if (v.getVehicleType() == null || repository.findTypeById(v.getVehicleType().getTypeId()) == null)
            throw new IllegalArgumentException("Invalid vehicle type.");
        v.setVehicleType(repository.findTypeById(v.getVehicleType().getTypeId()));
    }

    private void checkText(String text) {
        if (text == null || text.trim().isEmpty() || text.contains("|")
                || text.contains("\n") || text.contains("\r"))
            throw new IllegalArgumentException("Invalid text.");
    }
}