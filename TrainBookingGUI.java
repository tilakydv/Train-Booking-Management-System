package main;

import models.Passenger;
import models.Train;
import services.Booking;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class TrainBookingGUI extends JFrame {
    private ArrayList<Train> trains = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();
    private JTextArea outputArea;

    private static final String URL = "jdbc:mysql://localhost:3306/train_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root"; 
    private static final String PASSWORD = "Qwerty@223456"; 

    public TrainBookingGUI() {
        setTitle("Train Booking System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Train Booking System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(new Color(0, 102, 204));
        add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        JButton viewTrainsBtn = new JButton("View Trains");
        JButton bookBtn = new JButton("Book Ticket");
        JButton viewBookingsBtn = new JButton("View Bookings");
        JButton cancelBtn = new JButton("Cancel Booking");
        JButton updateBtn = new JButton("Update Contact");
        JButton exitBtn = new JButton("Exit");

        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.add(viewTrainsBtn);
        buttonPanel.add(bookBtn);
        buttonPanel.add(viewBookingsBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(exitBtn);

        add(buttonPanel, BorderLayout.CENTER);

        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.SOUTH);

    
        trains.add(new Train("Express Train", "Lucknow", "Delhi", 5, 500));
        trains.add(new Train("Superfast Train", "Lucknow", "Mumbai", 3, 1000));
        trains.add(new Train("Local Train", "Kanpur", "Varanasi", 4, 300));
        trains.add(new Train("Shatabdi Express", "Delhi", "Bhopal", 2, 1200));
        trains.add(new Train("Rajdhani Express", "Mumbai", "Kolkata", 6, 1500));


        viewTrainsBtn.addActionListener(e -> showTrains());
        bookBtn.addActionListener(e -> openBookingForm());
        viewBookingsBtn.addActionListener(e -> showBookings());
        cancelBtn.addActionListener(e -> cancelBooking());
        updateBtn.addActionListener(e -> updateContact());
        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void showTrains() {
        outputArea.setText("Available Trains:\n");
        for (Train t : trains) {
            outputArea.append("Train ID: " + t.getTrainID() + " | " + t.getSource() + " → " + t.getDestination() +
                    " | Seats: " + t.getAvailableSeats() + " | Fare: ₹" + t.getFare() + "\n");
        }
    }

    private void openBookingForm() {
        ArrayList<String> sources = new ArrayList<>();
        ArrayList<String> destinations = new ArrayList<>();
        for (Train t : trains) {
            if (!sources.contains(t.getSource())) sources.add(t.getSource());
            if (!destinations.contains(t.getDestination())) destinations.add(t.getDestination());
        }

        JComboBox<String> sourceCombo = new JComboBox<>(sources.toArray(new String[0]));
        JComboBox<String> destCombo = new JComboBox<>(destinations.toArray(new String[0]));
        JTextField passengerCountField = new JTextField();

        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(350, 160));

        JLabel srcLabel = new JLabel("Source:");
        JLabel destLabel = new JLabel("Destination:");
        JLabel countLabel = new JLabel("Number of Passengers:");

        srcLabel.setBounds(10, 10, 150, 25);
        sourceCombo.setBounds(170, 10, 150, 25);
        destLabel.setBounds(10, 45, 150, 25);
        destCombo.setBounds(170, 45, 150, 25);
        countLabel.setBounds(10, 80, 150, 25);
        passengerCountField.setBounds(170, 80, 150, 25);

        panel.add(srcLabel);
        panel.add(sourceCombo);
        panel.add(destLabel);
        panel.add(destCombo);
        panel.add(countLabel);
        panel.add(passengerCountField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Book Train", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String source = (String) sourceCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        int count;
        try {
            count = Integer.parseInt(passengerCountField.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid passenger count.");
            return;
        }

        ArrayList<Train> availableTrains = new ArrayList<>();
        for (Train t : trains) {
            if (t.getSource().equalsIgnoreCase(source) && t.getDestination().equalsIgnoreCase(dest)) {
                availableTrains.add(t);
            }
        }

        if (availableTrains.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No trains available for that route.");
            return;
        }

        Train selectedTrain = (Train) JOptionPane.showInputDialog(this, "Choose Train:", "Available Trains",
                JOptionPane.PLAIN_MESSAGE, null, availableTrains.toArray(), availableTrains.get(0));

        if (selectedTrain == null) return;

        ArrayList<Passenger> passengers = new ArrayList<>();
        int bookableSeats = 0;

        for (int i = 0; i < count; i++) {
            JTextField name = new JTextField();
            JTextField email = new JTextField();
            JTextField ageField = new JTextField();

            JPanel passPanel = new JPanel(new GridLayout(3, 2));
            passPanel.add(new JLabel("Name:"));
            passPanel.add(name);
            passPanel.add(new JLabel("Email:"));
            passPanel.add(email);
            passPanel.add(new JLabel("Age:"));
            passPanel.add(ageField);

            int passResult = JOptionPane.showConfirmDialog(this, passPanel, "Passenger " + (i + 1),
                    JOptionPane.OK_CANCEL_OPTION);
            if (passResult != JOptionPane.OK_OPTION) return;

            int age = Integer.parseInt(ageField.getText().trim());
            if (age >= 5) bookableSeats++;
            passengers.add(new Passenger(name.getText().trim(), email.getText().trim(), age));
        }

        if (selectedTrain.getAvailableSeats() < bookableSeats) {
            JOptionPane.showMessageDialog(this, "Not enough seats available.");
            return;
        }

        String email = JOptionPane.showInputDialog(this, "Enter your Email:");
        String whatsapp;
        while (true) {
            whatsapp = JOptionPane.showInputDialog(this, "Enter 10-digit WhatsApp:");
            if (whatsapp != null && whatsapp.matches("\\d{10}")) 
            break;
            JOptionPane.showMessageDialog(this, "Invalid number. Must be 10 digits.");
        }

        for (Passenger p : passengers) {
            if (p.getAge() >= 5) selectedTrain.bookSeat();
        }

        Booking booking = new Booking(passengers, selectedTrain, email, whatsapp);
        booking.saveToDatabase();
        bookings.add(booking);
        
        StringBuilder sb = new StringBuilder();
        sb.append("🎫 Booking Successful!\n");
        sb.append("Booking ID: ").append(booking.getBookingID()).append("\n");
        sb.append("Train: ").append(selectedTrain.getName()).append("\n");
        sb.append("Passengers:\n");
        for (Passenger p : passengers) {
            sb.append(" - ").append(p.getName()).append(" (Age: ").append(p.getAge()).append(")\n");
        }
        sb.append("Total Fare (Excludes children under 5): ₹").append(booking.getTotalFare()).append("\n");

        outputArea.setText(sb.toString());
    }

    private void showBookings() {
        outputArea.setText("");
        if (bookings.isEmpty()) {
            outputArea.setText("No bookings found.\n");
        } else {
            for (Booking b : bookings) {
                outputArea.append("Booking ID: " + b.getBookingID() + " | Email: " + b.getEmail() +
                        " | WhatsApp: " + b.getWhatsapp() + " | Fare: ₹" + b.getTotalFare() + "\n");
            }
        }
    }

    private void cancelBooking() {
        String input = JOptionPane.showInputDialog(this, "Enter Booking ID to cancel:");
        if (input == null) return;
        try {
            int id = Integer.parseInt(input);
            Booking found = null;
            for (Booking b : bookings) {
                if (b.getBookingID() == id) {
                    found = b;
                    break;
                }
            }
            if (found != null) {
                found.cancelBooking();
                bookings.remove(found);
                outputArea.setText("❌ Booking cancelled successfully.\n");
            } else {
                outputArea.setText("Booking ID not found.\n");
            }
        } catch (Exception ex) {
            outputArea.setText("Invalid input.\n");
        }
    }

    private void updateContact() {
        String input = JOptionPane.showInputDialog(this, "Enter Booking ID to update:");
        if (input == null) return;
        try {
            int id = Integer.parseInt(input);
            Booking found = null;
            for (Booking b : bookings) {
                if (b.getBookingID() == id) {
                    found = b;
                    break;
                }
            }
            if (found != null) {
                JTextField email = new JTextField();
                JTextField whatsapp = new JTextField();
                JPanel panel = new JPanel(new GridLayout(2, 2));
                panel.add(new JLabel("New Email:"));
                panel.add(email);
                panel.add(new JLabel("New WhatsApp:"));
                panel.add(whatsapp);

                int result = JOptionPane.showConfirmDialog(this, panel, "Update Contact", JOptionPane.OK_CANCEL_OPTION);
                if (result == JOptionPane.OK_OPTION) {
                    found.updateContactDetails(email.getText(), whatsapp.getText());
                    updateContactInDatabase(id, email.getText(), whatsapp.getText());
                    outputArea.setText("Contact details updated.\n");
                }
            } else {
                outputArea.setText("Booking not found.\n");
            }
        } catch (Exception ex) {
            outputArea.setText("Invalid input.\n");
        }
    }

    private void updateContactInDatabase(int bookingID, String newEmail, String newWhatsapp) {
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            String query = "UPDATE bookings SET email = ?, whatsapp = ? WHERE booking_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, newEmail);
                stmt.setString(2, newWhatsapp);
                stmt.setInt(3, bookingID);
                int rowsUpdated = stmt.executeUpdate();
                if (rowsUpdated > 0) {
                    System.out.println("Contact details updated successfully in the database.");
                } else {
                    System.out.println("No booking found with the given ID.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TrainBookingGUI gui = new TrainBookingGUI();
            gui.setVisible(true);
        });
    }
}