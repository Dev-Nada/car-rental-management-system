import java.time.LocalDate;
import repository.UserRepository;
import repository.VehicleRepository;
import repository.RentalRepository;
import service.ReportService;
import model.RevenueReport;

/** Run from the project root after copying test-data/data into data/. */
public class ReportServiceTest {
    public static void main(String[] args) {
        UserRepository users = new UserRepository();
        VehicleRepository vehicles = new VehicleRepository();
        RentalRepository rentals = new RentalRepository(vehicles, users);
        ReportService reports = new ReportService(rentals, vehicles);

        if (rentals.getAll().size() != 10) throw new AssertionError("Expected 10 rentals");
        if (reports.getRentalsByCustomer(101).size() != 4) throw new AssertionError("Customer filter failed");
        if (reports.getRentalsByVehicle("V01").size() != 1) throw new AssertionError("Vehicle filter failed");
        if (reports.getRentalsByDate(LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-03")).size() != 3)
            throw new AssertionError("Date filter failed");
        RevenueReport revenue = reports.getRevenueReport(LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-10"));
        if (revenue.getCompletedRentalCount() != 5) throw new AssertionError("Completed count should be 5");
        if (Math.abs(revenue.getTotalRevenue() - 15600.0) > 0.001) throw new AssertionError("Revenue total is incorrect: " + revenue.getTotalRevenue());
        if (reports.getVehicleReports().size() != 10) throw new AssertionError("Expected 10 vehicle report rows");
        if (!"Unavailable".equals(reports.getVehicleReports().get(2).getStatus()))
            throw new AssertionError("Maintenance should display as Unavailable");

        System.out.println("ALL REPORT TESTS PASSED");
        System.out.println("Rentals: 10 | Customer 101: 4 | V01: 1 | Date range: 3");
        System.out.println("Completed rentals: " + revenue.getCompletedRentalCount() + " | Revenue: " + revenue.getTotalRevenue());
    }
}
