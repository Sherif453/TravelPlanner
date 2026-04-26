package com.example.travelplanner.models;

public class User {
    public String uid;
    public String name;
    public String email;
    public long createdAt;

    // Required empty constructor for Firebase
    public User() {}

    public User(String uid, String name, String email, long createdAt) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.createdAt = createdAt;
    }
}
