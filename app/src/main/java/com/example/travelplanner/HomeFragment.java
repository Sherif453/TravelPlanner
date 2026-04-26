package com.example.travelplanner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.travelplanner.utils.AppConfig;
import com.example.travelplanner.utils.AppPreferences;
import com.google.firebase.auth.FirebaseAuth;

public class HomeFragment extends Fragment {

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted && isAdded()) {
                    Toast.makeText(requireContext(), "Notifications enabled", Toast.LENGTH_SHORT).show();
                    enqueueHomeNotificationWorkIfNeeded();
                }
            });

    private Button btnDestinations, btnFavorites, btnProfile, btnSettings, btnAbout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        btnDestinations = view.findViewById(R.id.btnDestinations);
        btnFavorites = view.findViewById(R.id.btnFavorites);
        btnProfile = view.findViewById(R.id.btnProfile);
        btnSettings = view.findViewById(R.id.btnSettings);
        btnAbout = view.findViewById(R.id.btnAbout);

        btnDestinations.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_destination));

        btnFavorites.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_favorites));

        btnProfile.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_profile));

        btnSettings.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_settings));

        btnAbout.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_about));

        setupMenu();

        if (AppPreferences.areNotificationsEnabled(requireContext())) {
            requestNotifPermissionIfNeeded();
            enqueueHomeNotificationWorkIfNeeded();
        }

        return view;
    }

    private void setupMenu() {
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull android.view.MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_home, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                NavController nav = Navigation.findNavController(requireView());

                if (item.getItemId() == R.id.action_profile) {
                    nav.navigate(R.id.action_home_to_profile);
                    return true;
                }

                if (item.getItemId() == R.id.action_logout) {
                    FirebaseAuth.getInstance().signOut();

                    NavOptions options = new NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, true)
                            .build();

                    nav.navigate(R.id.loginFragment, null, options);
                    return true;
                }

                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void enqueueHomeNotificationWorkIfNeeded() {
        long now = System.currentTimeMillis();
        long lastNotificationAt = AppPreferences.getLastHomeNotificationAt(requireContext());
        if (now - lastNotificationAt < AppConfig.HOME_NOTIFICATION_MIN_INTERVAL_MS) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(com.example.travelplanner.workers.HomeNotifyWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(requireContext())
                .enqueueUniqueWork(AppConfig.HOME_NOTIFICATION_WORK_NAME, ExistingWorkPolicy.REPLACE, work);
        AppPreferences.setLastHomeNotificationAt(requireContext(), now);
    }

    private void requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int granted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS);
            if (granted != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
