package model;

public class Customer extends User {
    private String phoneNumber;
    private String address;
    private String drivingLicense;
    private int numberOfRentals;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDrivingLicense() {
        return drivingLicense;
    }

    public void setDrivingLicense(String drivingLicense) {
        this.drivingLicense = drivingLicense;
    }

    public int getNumberOfRentals() {
        return numberOfRentals;
    }

    public void setNumberOfRentals(int numberOfRentals) {
        this.numberOfRentals = numberOfRentals;
    }

    public Customer(String username, int userid, String password, String role, String phoneNumber, String address,
            String drivingLicense, int numberOfRentals) {
        super(username, userid, password, role);
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.drivingLicense = drivingLicense;
        this.numberOfRentals = numberOfRentals;

    }

}
