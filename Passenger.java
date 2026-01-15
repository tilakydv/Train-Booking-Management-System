package models;

public class Passenger {
private String name;
private String email;
private int age;

public Passenger(String name, String email, int age) {
    this.name = name;
    this.email = email;
    this.age = age;
}

public int getAge() {
    return age;
 }

public String getName() {
    return name;
}

public String getEmail() {
    return email;
}
} 
