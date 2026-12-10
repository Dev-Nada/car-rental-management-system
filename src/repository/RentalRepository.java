package repository;

import model.Rental;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalRepository {
    private static final String RENTALS_FILE_NAME = "rentals.txt";

    public List<Rental> getAll() {
        List<Rental> rentals = new ArrayList<>();
        if (!FileManager.fileExists(RENTALS_FILE_NAME)) {
            FileManager.createFile(RENTALS_FILE_NAME);
            return rentals;
        }

        ArrayList<String> lines = FileManager.readAllLines(RENTALS_FILE_NAME);
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            Rental rental = fromFileLine(line);
            if (rental != null) {
                rentals.add(rental);
            }
        }
        return rentals;
    }

    public Rental findById(String rentalId) {
        if (rentalId == null || rentalId.trim().isEmpty()) {
            return null;
        }
        for (Rental rental : getAll()) {
            if (rentalId.equals(rental.getRentalId())) {
                return rental;
            }
        }
        return null;
    }

    public boolean save(Rental rental) {
        if (rental == null || rental.getRentalId() == null || rental.getRentalId().trim().isEmpty()) {
            return false;
        }
        if (findById(rental.getRentalId()) != null) {
            return false;
        }

        if (!FileManager.fileExists(RENTALS_FILE_NAME)) {
            FileManager.createFile(RENTALS_FILE_NAME);
        }
        FileManager.appendFile(RENTALS_FILE_NAME, toFileLine(rental));
        return true;
    }

    public boolean update(Rental updatedRental) {
        if (updatedRental == null || updatedRental.getRentalId() == null) {
            return false;
        }

        List<Rental> allRentals = getAll();
        boolean found = false;

        for (int i = 0; i < allRentals.size(); i++) {
            if (updatedRental.getRentalId().equals(allRentals.get(i).getRentalId())) {
                allRentals.set(i, updatedRental);
                found = true;
                break;
            }
        }

        if (!found) {
            return false;
        }

        if (!FileManager.fileExists(RENTALS_FILE_NAME)) {
            FileManager.createFile(RENTALS_FILE_NAME);
        }

        if (allRentals.isEmpty()) {
            FileManager.writeFile(RENTALS_FILE_NAME, "");
            return true;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < allRentals.size(); i++) {
            sb.append(toFileLine(allRentals.get(i)));
            if (i < allRentals.size() - 1) {
                sb.append("\n");
            }
        }
        FileManager.writeFile(RENTALS_FILE_NAME, sb.toString());
        return true;
    }

    private String toFileLine(Rental rental) {
        String customerId = (rental.getCustomer() != null)
                ? String.valueOf(rental.getCustomer().getUserid())
                : "";
        String vehicleId = (rental.getVehicle() != null && rental.getVehicle().getId() != null)
                ? rental.getVehicle().getId()
                : "";
        String actualReturn = (rental.getActualReturnDate() != null)
                ? rental.getActualReturnDate().toString()
                : "null";

        return rental.getRentalId() + ","
                + customerId + ","
                + vehicleId + ","
                + rental.getStartDate() + ","
                + rental.getExpectedReturnDate() + ","
                + actualReturn + ","
                + rental.getDailyPrice() + ","
                + rental.getTotalCost();
    }

    private Rental fromFileLine(String line) {
        String[] parts = line.split(",");
        if (parts.length < 8) {
            return null;
        }

        String rentalId = parts[0].trim();
        LocalDate startDate = LocalDate.parse(parts[3].trim());
        LocalDate expectedReturnDate = LocalDate.parse(parts[4].trim());
        LocalDate actualReturnDate = ("null".equalsIgnoreCase(parts[5].trim()) || parts[5].trim().isEmpty())
                ? null
                : LocalDate.parse(parts[5].trim());
        double dailyPrice = Double.parseDouble(parts[6].trim());
        double totalCost = Double.parseDouble(parts[7].trim());

        Rental rental = new Rental(
                rentalId,
                null,
                null,
                startDate,
                expectedReturnDate,
                dailyPrice,
                totalCost
        );
        rental.setActualReturnDate(actualReturnDate);
        return rental;
    }
}
