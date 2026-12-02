package com.example.cookbookapp.models;

public class User {
    private String username;
    private String email;

    public User(int id, String username, String email, String password) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
}
