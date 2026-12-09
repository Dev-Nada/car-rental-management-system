package service;

import model.Vehicle;
import model.VehicleType;
import repository.VehicleRepository;
import java.util.ArrayList;
import java.util.List;

public class VehicleSearchService {
    private final VehicleRepository vehicleRepository;

    public VehicleSearchService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.getAll();
    }

    public List<Vehicle> searchByBrand(String brand) {
        List<Vehicle> results = new ArrayList<>();
        if (brand == null || brand.trim().isEmpty()) {
            return vehicleRepository.getAll();
        }
        String target = brand.trim().toLowerCase();
        for (Vehicle v : vehicleRepository.getAll()) {
            if (v.getBrand() != null && v.getBrand().toLowerCase().contains(target)) {
                results.add(v);
            }
        }
        return results;
    }

    public List<Vehicle> searchByType(VehicleType type) {
        List<Vehicle> results = new ArrayList<>();
        if (type == null || type.getTypeId() == null) {
            return vehicleRepository.getAll();
        }
        for (Vehicle v : vehicleRepository.getAll()) {
            if (v.getVehicleType() != null && type.getTypeId().equals(v.getVehicleType().getTypeId())) {
                results.add(v);
            }
        }
        return results;
    }

    public List<Vehicle> filterByMaxDailyPrice(double maxPrice) {
        if (maxPrice <= 0 || !Double.isFinite(maxPrice)) {
            throw new IllegalArgumentException("Invalid maximum daily price.");
        }
        List<Vehicle> results = new ArrayList<>();
        for (Vehicle v : vehicleRepository.getAll()) {
            if (v.getDailyPrice() <= maxPrice) {
                results.add(v);
            }
        }
        return results;
    }

    public List<Vehicle> searchVehicles(String brand, VehicleType type, Double maxPrice) {
        if (maxPrice != null && (maxPrice <= 0 || !Double.isFinite(maxPrice))) {
            throw new IllegalArgumentException("Invalid maximum daily price.");
        }

        List<Vehicle> results = new ArrayList<>();
        String targetBrand = (brand == null) ? "" : brand.trim().toLowerCase();

        for (Vehicle v : vehicleRepository.getAll()) {
            boolean matchesBrand = targetBrand.isEmpty()
                    || (v.getBrand() != null && v.getBrand().toLowerCase().contains(targetBrand));

            boolean matchesType = (type == null || type.getTypeId() == null)
                    || (v.getVehicleType() != null && type.getTypeId().equals(v.getVehicleType().getTypeId()));

            boolean matchesPrice = (maxPrice == null) || (v.getDailyPrice() <= maxPrice);

            if (matchesBrand && matchesType && matchesPrice) {
                results.add(v);
            }
        }
        return results;
    }
}