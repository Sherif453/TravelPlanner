package com.example.travelplanner;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashFragment extends Fragment {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigationTask;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_splash, container, false);

        ImageView logo = view.findViewById(R.id.splashLogo);
        Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        logo.startAnimation(anim);

        navigationTask = () -> routeFromSplash(view);
        handler.postDelayed(navigationTask, 3000);

        return view;
    }

    private void routeFromSplash(View rootView) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            navigateFromSplash(rootView, R.id.action_splash_to_login);
            return;
        }

        user.reload().addOnCompleteListener(task -> {
            if (!isAdded() || getView() == null) {
                return;
            }

            FirebaseUser refreshedUser = auth.getCurrentUser();
            if (refreshedUser != null && refreshedUser.isEmailVerified()) {
                navigateFromSplash(rootView, R.id.action_splash_to_home);
                return;
            }

            auth.signOut();
            navigateFromSplash(rootView, R.id.action_splash_to_login);
        });
    }

    private void navigateFromSplash(View rootView, int actionId) {
        NavController navController = Navigation.findNavController(rootView);
        if (navController.getCurrentDestination() == null
                || navController.getCurrentDestination().getId() != R.id.splashFragment) {
            return;
        }

        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.splashFragment, true)
                .build();
        navController.navigate(actionId, null, options);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (navigationTask != null) {
            handler.removeCallbacks(navigationTask);
            navigationTask = null;
        }
    }
}
