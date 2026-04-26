package com.example.travelplanner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.travelplanner.utils.AppConfig;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvCreatedAt;
    private Button btnBack;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvCreatedAt = view.findViewById(R.id.tvCreatedAt);
        btnBack = view.findViewById(R.id.btnBack);
        progressBar = view.findViewById(R.id.progressBarProfile);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        loadProfile(view);

        return view;
    }

    private void loadProfile(View rootView) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Please login again.", Toast.LENGTH_SHORT).show();
            if (isAdded()) {
                Navigation.findNavController(rootView).navigate(R.id.loginFragment);
            }
            return;
        }

        bindFallbackProfile(user);

        String uid = user.getUid();
        setLoading(true);

        FirebaseDatabase.getInstance(AppConfig.FIREBASE_DB_URL)
                .getReference("users")
                .child(uid)
                .get()
                .addOnCompleteListener(task -> {
                    setLoading(false);

                    if (!task.isSuccessful() || task.getResult() == null) {
                        Toast.makeText(requireContext(), "Failed to load saved profile data", Toast.LENGTH_LONG).show();
                        return;
                    }

                    DataSnapshot snapshot = task.getResult();
                    if (!snapshot.exists()) {
                        Toast.makeText(requireContext(), "Showing account info only. No saved profile data found.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    Long createdAt = snapshot.child("createdAt").getValue(Long.class);

                    tvName.setText(name != null ? name : "N/A");
                    tvEmail.setText(email != null ? email : "N/A");

                    if (createdAt != null) {
                        String dateStr = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                                .format(new Date(createdAt));
                        tvCreatedAt.setText(dateStr);
                    } else {
                        tvCreatedAt.setText("N/A");
                    }
                });
    }

    private void setLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        btnBack.setEnabled(!loading);
    }

    private void bindFallbackProfile(FirebaseUser user) {
        tvName.setText("N/A");
        tvEmail.setText(user.getEmail() != null ? user.getEmail() : "N/A");
        tvCreatedAt.setText("N/A");
    }
}
