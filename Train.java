package models;


public class Train {
private static int idCounter = 1;
private int trainID;
private String name;
private String source;
private String destination;
private int availableSeats;
private int fare;

public Train(String name, String source, String destination, int availableSeats, int fare) {
    this.trainID = idCounter++;
    this.name = name;
    this.source = source;
    this.destination = destination;
    this.availableSeats = availableSeats;
    this.fare = fare;
}

public int getTrainID() {
return trainID;
}

public String getName() {
return name;
}

public String getSource() {
return source;
}

public String getDestination() {
return destination;
}

public int getAvailableSeats() {
return availableSeats;
}

public int getFare() {
return fare;
}

public void bookSeat() {
if (availableSeats > 0) availableSeats--;
}

public void cancelSeat() {
availableSeats++;
}

public String toString() {
return name + " (" + source + " to " + destination + ")";
}
} 