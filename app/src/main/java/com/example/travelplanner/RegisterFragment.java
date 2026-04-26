package com.example.travelplanner;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.example.travelplanner.models.User;
import com.example.travelplanner.utils.AppConfig;
import com.example.travelplanner.utils.Validation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterFragment extends Fragment {

    private EditText etName, etEmail, etPassword;
    private Button btnRegister;
    private ProgressBar progressBar;

    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View view = inflater.inflate(R.layout.fragment_register, container, false);

        etName = view.findViewById(R.id.etName);
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnRegister = view.findViewById(R.id.btnRegister);
        progressBar = view.findViewById(R.id.progressBarRegister);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        auth = FirebaseAuth.getInstance();

        btnRegister.setOnClickListener(v -> handleRegister(view));

        return view;
    }

    private void handleRegister(View rootView) {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Enter name");
            etName.requestFocus();
            return;
        }

        if (!Validation.isValidEmail(email)) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        if (!Validation.isValidPassword(password)) {
            etPassword.setError("Password must be at least 8 characters and include a letter and a number");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        setLoading(false);
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Signup failed";
                        showToast(msg);
                        return;
                    }

                    FirebaseUser firebaseUser = auth.getCurrentUser();
                    if (firebaseUser == null) {
                        setLoading(false);
                        showToast("User creation failed.");
                        return;
                    }

                    String uid = firebaseUser.getUid();
                    User user = new User(uid, name, email, System.currentTimeMillis());
                    FirebaseDatabase db = FirebaseDatabase.getInstance(AppConfig.FIREBASE_DB_URL);

                    db.getReference("users")
                            .child(uid)
                            .setValue(user)
                            .addOnCompleteListener(dbTask -> {
                                if (!dbTask.isSuccessful()) {
                                    setLoading(false);
                                    String msg = (dbTask.getException() != null)
                                            ? dbTask.getException().getMessage()
                                            : "Failed to save user data";
                                    showToast(msg);
                                    return;
                                }

                                firebaseUser.sendEmailVerification()
                                        .addOnCompleteListener(verificationTask -> {
                                            auth.signOut();
                                            setLoading(false);

                                            if (!verificationTask.isSuccessful()) {
                                                showToast("Account created, but verification email could not be sent.");
                                            } else {
                                                showToast("Registered successfully. Verify your email, then log in.");
                                            }

                                            if (!isAdded()) {
                                                return;
                                            }

                                            NavOptions options = new NavOptions.Builder()
                                                    .setPopUpTo(R.id.registerFragment, true)
                                                    .build();
                                            Navigation.findNavController(rootView)
                                                    .navigate(R.id.action_register_to_login, null, options);
                                        });
                            });
                });
    }

    private void setLoading(boolean loading) {
        btnRegister.setEnabled(!loading);
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext().getApplicationContext(), message, Toast.LENGTH_LONG).show();
        }
    }
}
