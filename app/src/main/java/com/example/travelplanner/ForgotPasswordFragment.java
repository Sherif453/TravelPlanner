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
import androidx.navigation.Navigation;

import com.example.travelplanner.utils.Validation;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordFragment extends Fragment {

    private EditText etEmail;
    private Button btnSend, btnBack;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_forgot_password, container, false);

        etEmail = view.findViewById(R.id.etEmail);
        btnSend = view.findViewById(R.id.btnSendReset);
        btnBack = view.findViewById(R.id.btnBackToLogin);
        progressBar = view.findViewById(R.id.progressBarForgot);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        btnSend.setOnClickListener(v -> sendResetEmail());
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        return view;
    }

    private void sendResetEmail() {
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }
        if (!Validation.isValidEmail(email)) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        setLoading(true);

        FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        showToast("Reset link sent. Check your email, including spam.");
                    } else {
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Failed to send reset email";
                        showToast(msg);
                    }
                });
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        btnBack.setEnabled(!loading);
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
