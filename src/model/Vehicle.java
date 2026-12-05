package model;

public class Vehicle {
        private final String Id;
    private String brand;
    private String model;
    private int year;
    private double dailyPrice;
    private VehicleType type;
    private VehicleStatus status;

    public Vehicle(String id, String brand, String model,
            int year, double dailyPrice,
            VehicleType type) {

        this.Id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.dailyPrice = dailyPrice;
        this.type = type;
        this.status = VehicleStatus.Available;
    }

    public Vehicle(String id, String brand, String model,
            int year, double dailyPrice,
            VehicleType type, VehicleStatus status) {

        this.Id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.dailyPrice = dailyPrice;
        this.type = type;
        this.status = status;
    }

    public String getId() {
        return Id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public VehicleType getVehicleType() {
        return type;
    }

    public VehicleStatus getVehicleStatus() {
        return status;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setDailyPrice(double dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public void setVehicleType(VehicleType type) {
        this.type = type;
    }

    public void setVehicleStatus(VehicleStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return Id + " - " + brand + " " + model;
    }
}
