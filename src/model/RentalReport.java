package model;

import java.time.LocalDate;

/** Read-only row data prepared for the rental reports table. */
public class RentalReport {
    private final String rentalId;
    private final String customerName;
    private final String vehicleDescription;
    private final LocalDate startDate;
    private final LocalDate expectedReturnDate;
    private final LocalDate actualReturnDate;
    private final String status;
    private final double totalCost;

    public RentalReport(String rentalId, String customerName, String vehicleDescription,
            LocalDate startDate, LocalDate expectedReturnDate, LocalDate actualReturnDate,
            String status, double totalCost) {
        this.rentalId = rentalId;
        this.customerName = customerName;
        this.vehicleDescription = vehicleDescription;
        this.startDate = startDate;
        this.expectedReturnDate = expectedReturnDate;
        this.actualReturnDate = actualReturnDate;
        this.status = status;
        this.totalCost = totalCost;
    }

    public String getRentalId() { return rentalId; }
    public String getCustomerName() { return customerName; }
    public String getVehicleDescription() { return vehicleDescription; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public String getStatus() { return status; }
    public double getTotalCost() { return totalCost; }
}
