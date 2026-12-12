package model;

import java.time.LocalDate;

public class RevenueReport {
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final int completedRentalCount;
    private final double totalRevenue;

    public RevenueReport(LocalDate fromDate, LocalDate toDate, int completedRentalCount, double totalRevenue) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.completedRentalCount = completedRentalCount;
        this.totalRevenue = totalRevenue;
    }

    public LocalDate getFromDate() { return fromDate; }
    public LocalDate getToDate() { return toDate; }
    public int getCompletedRentalCount() { return completedRentalCount; }
    public double getTotalRevenue() { return totalRevenue; }
}
