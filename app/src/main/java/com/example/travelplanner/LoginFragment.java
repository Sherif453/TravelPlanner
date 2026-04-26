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
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.example.travelplanner.utils.Validation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginFragment extends Fragment {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister, btnForgotPassword;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View view = inflater.inflate(R.layout.fragment_login, container, false);

        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        btnRegister = view.findViewById(R.id.btnRegister);
        btnForgotPassword = view.findViewById(R.id.btnForgotPassword);
        progressBar = view.findViewById(R.id.progressBarLogin);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        auth = FirebaseAuth.getInstance();

        btnLogin.setOnClickListener(v -> handleLogin(view));

        btnRegister.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_login_to_register)
        );

        btnForgotPassword.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_login_to_forgotPassword)
        );

        return view;
    }

    private void handleLogin(View rootView) {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Validation.isValidEmail(email)) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        if (!Validation.isValidPassword(password)) {
            etPassword.setError("Password must be at least 8 characters and include a letter and a number");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    setLoading(false);

                    if (!task.isSuccessful()) {
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Login failed";
                        showToast(msg);
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        showToast("Login failed: user is unavailable.");
                        return;
                    }

                    if (!user.isEmailVerified()) {
                        auth.signOut();
                        showToast("Please verify your email before logging in.");
                        return;
                    }

                    if (!isAdded()) {
                        return;
                    }

                    NavController nav = Navigation.findNavController(rootView);
                    NavOptions options = new NavOptions.Builder()
                            .setPopUpTo(R.id.loginFragment, true)
                            .build();
                    nav.navigate(R.id.action_login_to_home, null, options);
                });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
        btnForgotPassword.setEnabled(!loading);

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
