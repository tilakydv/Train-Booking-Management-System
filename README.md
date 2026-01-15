Train Booking Management System
A full-stack Java application designed to manage train reservations, passenger data, and seat availability through a Swing-based GUI and MySQL database.


🚀 Features

Interactive GUI: User-friendly dashboard for seamless navigation between booking, viewing, and canceling tickets.



Real-Time Seat Management: Automatically tracks and updates seat availability upon booking or cancellation.


Automated Fare Calculation: Smart logic that identifies passenger age; children under 5 travel for free.


Persistent Storage: Full integration with MySQL using JDBC, ensuring data is retained across sessions.


Data Validation: Built-in checks for empty fields and invalid email/phone number formats.


🛠️ Tech Stack

Language: Java 


Frontend: Java Swing (GUI) 



Backend: MySQL Database 


Connectivity: JDBC (Java Database Connectivity) 


Tools: DBUtil for connection management 


🏗️ System Architecture
The project follows Object-Oriented Programming (OOP) principles to ensure code reusability and modularity:


Models: * User.java: Abstract base class for user properties.


Passenger.java: Manages individual traveler details.


Train.java: Represents train entities and route data.

Services:


Booking.java: Handles the core logic for transactions, fare calculation, and database synchronization.


Database:


DBUtil.java: Utility class for establishing MySQL connections.


📊 Database Schema
The system utilizes a relational database with the following primary tables:


Bookings: Stores booking_id, train_id, total_fare, and contact details.


Passengers: Stores individual passenger records linked to a booking_id.
