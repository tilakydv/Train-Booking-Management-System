package models;
public class User {
private String email;
private String whatsapp;

public User(String email, String whatsapp) {
    this.email = email;
    this.whatsapp = whatsapp;
}

public String getEmail() {                                                                          
return email;
}

public String getWhatsapp() {
return whatsapp;
}

public void setEmail(String email) {
this.email = email;
}

public void setWhatsapp(String whatsapp) {
this.whatsapp = whatsapp;
}
}