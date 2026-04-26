package com.example.travelplanner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.work.WorkManager;

import com.example.travelplanner.utils.AppConfig;
import com.example.travelplanner.utils.AppPreferences;

public class SettingsFragment extends Fragment {
    private Button btnBack;
    private Switch switchNotifications;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);
        btnBack = view.findViewById(R.id.btnBack);
        switchNotifications = view.findViewById(R.id.switchNotifications);

        switchNotifications.setChecked(AppPreferences.areNotificationsEnabled(requireContext()));
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppPreferences.setNotificationsEnabled(requireContext(), isChecked);
            if (!isChecked) {
                WorkManager.getInstance(requireContext())
                        .cancelUniqueWork(AppConfig.HOME_NOTIFICATION_WORK_NAME);
            }
            Toast.makeText(
                    requireContext(),
                    isChecked ? "Home notifications enabled" : "Home notifications disabled",
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        return view;
    }
}
