
package repository;

import model.Vehicle;
import model.VehicleType;
import model.VehicleStatus;
import java.util.ArrayList;
import java.util.List;

public class VehicleRepository {

    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<VehicleType> types = new ArrayList<>();

    private String vehiclesFile = "vehicles.txt";
    private String typesFile = "vehicle_types.txt";

    public VehicleRepository() {
        loadData();
    }

    public List<Vehicle> getAll() {
        return new ArrayList<>(vehicles);
    }

    public Vehicle findById(String id) {
        for (Vehicle v : vehicles) {
            if (v.getId().equals(id)) {
                return v;
            }
        }
        return null;
    }

    public void save(Vehicle v) {
        vehicles.add(v);
        saveVehicles();
    }

    public void update(Vehicle v) {
        int index = vehicles.indexOf(findById(v.getId()));

        if (index != -1) {
            vehicles.set(index, v);
            saveVehicles();
        }
    }

    public void delete(String id) {
        vehicles.remove(findById(id));
        saveVehicles();
    }

    public List<VehicleType> getAllTypes() {
        return new ArrayList<>(types);
    }

    public VehicleType findTypeById(String id) {
        for (VehicleType t : types) {
            if (t.getTypeId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public void saveType(VehicleType t) {
        types.add(t);
        saveTypes();
    }

    public void updateType(VehicleType t) {
        VehicleType oldType = findTypeById(t.getTypeId());

        if (oldType != null) {
            oldType.setTypeName(t.getTypeName());
            saveTypes();
        }
    }

    public void deleteType(String id) {
        types.remove(findTypeById(id));
        saveTypes();
    }

    private void loadData() {

        if (FileManager.fileExists(typesFile)) {

            for (String line : FileManager.readAllLines(typesFile)) {

                if (line.trim().isEmpty())
                    continue;

                String[] p = line.split("\\|");

                types.add(new VehicleType(p[0], p[1]));
            }
        }

        if (FileManager.fileExists(vehiclesFile)) {

            for (String line : FileManager.readAllLines(vehiclesFile)) {

                if (line.trim().isEmpty())
                    continue;

                String[] p = line.split("\\|");

                Vehicle v = new Vehicle(
                    p[0],
                    p[1],
                    p[2],
                    Integer.parseInt(p[3]),
                    Double.parseDouble(p[4]),
                    findTypeById(p[5]),
                    VehicleStatus.valueOf(p[6])
                );

                vehicles.add(v);
            }
        }
    }

    private void saveVehicles() {

        String data = "";

        for (Vehicle v : vehicles) {
            data += v.getId() + "|" +
                    v.getBrand() + "|" +
                    v.getModel() + "|" +
                    v.getYear() + "|" +
                    v.getDailyPrice() + "|" +
                    v.getVehicleType().getTypeId() + "|" +
                    v.getVehicleStatus() + "\n";
        }

        FileManager.writeFile(vehiclesFile, data);
    }

    private void saveTypes() {

        String data = "";

        for (VehicleType t : types) {
            data += t.getTypeId() + "|" +
                    t.getTypeName() + "\n";
        }

        FileManager.writeFile(typesFile, data);
    }
}
