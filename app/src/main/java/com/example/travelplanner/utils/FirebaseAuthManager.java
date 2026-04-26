package com.example.travelplanner.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FirebaseAuthManager {
    private static FirebaseAuthManager instance;
    private final FirebaseAuth auth;

    private FirebaseAuthManager() {
        auth = FirebaseAuth.getInstance();
    }

    public static FirebaseAuthManager getInstance() {
        if (instance == null) instance = new FirebaseAuthManager();
        return instance;
    }

    public FirebaseAuth getAuth() { return auth; }
    public FirebaseUser getCurrentUser() { return auth.getCurrentUser(); }
    public void logout() { auth.signOut(); }
}
