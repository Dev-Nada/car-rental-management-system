package model;

/** Read-only row data prepared for the vehicle status report. */
public class VehicleReport {
    private final String vehicleId;
    private final String brand;
    private final String model;
    private final String type;
    private final String status;

    public VehicleReport(String vehicleId, String brand, String model, String type, String status) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.status = status;
    }

    public String getVehicleId() { return vehicleId; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getType() { return type; }
    public String getStatus() { return status; }
}
