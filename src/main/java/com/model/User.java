package com.model;

public class User {
    private String id;
    private  String firstName;
    private  String lastName;
    private String email;

    public User(String id,String firstname, String lastname, String email) {
        this.id=id;
        this.firstName=firstname;
        this.lastName=lastname;
        this.email=email;
    }

    public String getId(){
        return id;
    }

    public String getFirstName(){
        return firstName;
    }

    public String getLastname() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }
}
