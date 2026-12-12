
package ui;

import service.RentalService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReturnVehiclePanel extends JPanel {

    private final RentalService rentalService;

    private final JTextField rentalIdField = new JTextField(15);
    private final JTextField returnDateField =
            new JTextField(LocalDate.now().toString(), 15);

    public ReturnVehiclePanel(RentalService rentalService) {

        this.rentalService = rentalService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel(
                "Return Vehicle",
                SwingConstants.CENTER
        );

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        formPanel.add(new JLabel("Rental ID:"));
        formPanel.add(rentalIdField);

        formPanel.add(new JLabel("Actual Return Date (yyyy-mm-dd):"));
        formPanel.add(returnDateField);

        JButton returnButton = new JButton("Return Vehicle");
        JButton clearButton = new JButton("Clear");

        formPanel.add(returnButton);
        formPanel.add(clearButton);

        add(title, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        returnButton.addActionListener(e -> returnVehicle());
        clearButton.addActionListener(e -> clearFields());
    }

    private void returnVehicle() {

        String rentalId = rentalIdField.getText().trim();

        if (rentalId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Rental ID.");
            return;
        }

        try {
            LocalDate returnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            boolean success =
                    rentalService.returnVehicle(rentalId, returnDate);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Vehicle returned successfully!"
                );
                clearFields();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Rental not found or could not be updated."
                );
            }

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date. Use yyyy-mm-dd."
            );
        }
    }

    private void clearFields() {
        rentalIdField.setText("");
        returnDateField.setText(LocalDate.now().toString());
    }
}
