package model;

import java.time.LocalDate;

/** Summary of completed rentals whose start date is inside the selected period. */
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
