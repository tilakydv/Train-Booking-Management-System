package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;

import models.Passenger;
import models.Train;
import models.User;
import db.DBUtil;

public class Booking {
private static int bookingCounter = 1000;
private int bookingID;
private ArrayList<Passenger> passengers;
private Train train;
private User user;
private int totalFare;

public Booking(ArrayList<Passenger> passengers, Train train, String email, String whatsapp) {
    this.bookingID = bookingCounter++;
    this.passengers = passengers;
    this.train = train;
    this.user = new User(email, whatsapp);

    int farePayingCount = 0;
    for (Passenger p : passengers) {
        if (p.getAge() >= 5) {
            farePayingCount++;
        }
    }
    this.totalFare = farePayingCount * train.getFare();
    }

    public int getBookingID() {
        return bookingID;
    }

    public String getEmail() {
        return user.getEmail();
    }

    public String getWhatsapp() {
        return user.getWhatsapp();
    }

    public int getTotalFare() {
        return totalFare;
    }

    public void cancelBooking() {
    for (Passenger p : passengers) {
        if (p.getAge() >= 5) {
            train.cancelSeat();
        }
    }
    }

    public void updateContactDetails(String newEmail, String newWhatsapp) {
        user.setEmail(newEmail);
        user.setWhatsapp(newWhatsapp);
        updateContactInDatabase(newEmail, newWhatsapp);
    }

    private void updateContactInDatabase(String newEmail, String newWhatsapp) {
    try (Connection conn = DBUtil.getConnection()) {
        String updateQuery = "UPDATE bookings SET email = ?, whatsapp = ? WHERE booking_id = ?";
            
        try (PreparedStatement stmt = conn.prepareStatement(updateQuery)) {
                stmt.setString(1, newEmail);
                stmt.setString(2, newWhatsapp);
                stmt.setInt(3, this.bookingID); 
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Contact details updated successfully in the database.");
                } else {
                    System.out.println("No booking found with the given ID in the database.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveToDatabase() {
        try {
            Connection conn = DBUtil.getConnection(); 
            conn.setAutoCommit(false); 

            String insertBooking = "INSERT INTO bookings (train_id, email, whatsapp, total_fare) VALUES (?, ?, ?, ?)";
            PreparedStatement bookingStmt = conn.prepareStatement(insertBooking, PreparedStatement.RETURN_GENERATED_KEYS);
            bookingStmt.setInt(1, train.getTrainID());
            bookingStmt.setString(2, user.getEmail());
            bookingStmt.setString(3, user.getWhatsapp());
            bookingStmt.setInt(4, totalFare);
            int rowsAffected = bookingStmt.executeUpdate();
    
            if (rowsAffected == 0) {
                throw new Exception("Booking insertion failed, no rows affected.");
            }

            java.sql.ResultSet generatedKeys = bookingStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                this.bookingID = generatedKeys.getInt(1); 
            } else {
                throw new Exception("Failed to retrieve booking ID from database.");
            }
    
    
            String insertPassenger = "INSERT INTO passengers (booking_id, name, email, age) VALUES (?, ?, ?, ?)";
            PreparedStatement passengerStmt = conn.prepareStatement(insertPassenger);
            for (Passenger p : passengers) {
                passengerStmt.setInt(1, bookingID); 
                passengerStmt.setString(2, p.getName());
                passengerStmt.setString(3, p.getEmail());
                passengerStmt.setInt(4, p.getAge());
                passengerStmt.addBatch();
            }
            passengerStmt.executeBatch();
    
            conn.commit(); 
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
