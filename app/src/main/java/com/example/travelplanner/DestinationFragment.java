package com.example.travelplanner;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelplanner.utils.Validation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class DestinationFragment extends Fragment {

    private DestinationViewModel viewModel;
    private DestinationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_destination, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(DestinationViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvDestinations);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DestinationAdapter(new ArrayList<>(), new DestinationAdapter.Listener() {
            @Override
            public void onToggleFavorite(Destination d) {
                viewModel.toggleFavorite(d.getId());
            }

            @Override
            public void onPlan(Destination d) {
                showPlanDialog(d);
            }

            @Override
            public void onDetails(Destination d) {
                showDestinationDetails(d);
            }

            @Override
            public void onDelete(Destination d) {
                viewModel.deleteDestination(d.getId());
            }
        });
        rv.setAdapter(adapter);

        viewModel.getDestinations().observe(getViewLifecycleOwner(), adapter::updateList);

        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showAddDialog());

        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        return view;
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_destination, null);
        EditText edtName = dialogView.findViewById(R.id.edtName);
        EditText edtCountry = dialogView.findViewById(R.id.edtCountry);
        EditText edtDescription = dialogView.findViewById(R.id.edtDescription);

        builder.setView(dialogView);
        builder.setPositiveButton("Add", null);
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = edtName.getText().toString().trim();
                    String country = edtCountry.getText().toString().trim();
                    String description = edtDescription.getText().toString().trim();

                    if (TextUtils.isEmpty(name)) {
                        edtName.setError("Enter a destination name");
                        edtName.requestFocus();
                        return;
                    }

                    if (TextUtils.isEmpty(country)) {
                        edtCountry.setError("Enter a country");
                        edtCountry.requestFocus();
                        return;
                    }

                    viewModel.addDestination(new Destination(name, country, description));
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void showPlanDialog(Destination destination) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_plan_trip, null);
        EditText edtStart = dialogView.findViewById(R.id.edtStart);
        EditText edtEnd = dialogView.findViewById(R.id.edtEnd);
        EditText edtNotes = dialogView.findViewById(R.id.edtNotes);

        if (destination.getTripStartDate() != null) {
            edtStart.setText(destination.getTripStartDate());
        }
        if (destination.getTripEndDate() != null) {
            edtEnd.setText(destination.getTripEndDate());
        }
        if (destination.getTripNotes() != null) {
            edtNotes.setText(destination.getTripNotes());
        }

        builder.setView(dialogView);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String start = edtStart.getText().toString().trim();
                    String end = edtEnd.getText().toString().trim();
                    String notes = edtNotes.getText().toString().trim();

                    if (TextUtils.isEmpty(start) && TextUtils.isEmpty(end) && TextUtils.isEmpty(notes)) {
                        viewModel.saveTrip(destination.getId(), null, null, null);
                        dialog.dismiss();
                        return;
                    }

                    if (TextUtils.isEmpty(start)) {
                        edtStart.setError("Enter a start date");
                        edtStart.requestFocus();
                        return;
                    }

                    if (TextUtils.isEmpty(end)) {
                        edtEnd.setError("Enter an end date");
                        edtEnd.requestFocus();
                        return;
                    }

                    if (!Validation.isValidTripDate(start)) {
                        edtStart.setError("Use YYYY-MM-DD");
                        edtStart.requestFocus();
                        return;
                    }

                    if (!Validation.isValidTripDate(end)) {
                        edtEnd.setError("Use YYYY-MM-DD");
                        edtEnd.requestFocus();
                        return;
                    }

                    if (!Validation.isEndDateOnOrAfterStartDate(start, end)) {
                        edtEnd.setError("End date must be on or after start date");
                        edtEnd.requestFocus();
                        return;
                    }

                    viewModel.saveTrip(destination.getId(), start, end, notes.isEmpty() ? null : notes);
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void showDestinationDetails(Destination destination) {
        StringBuilder details = new StringBuilder();
        details.append(destination.getName())
                .append(" - ")
                .append(destination.getCountry());

        if (!TextUtils.isEmpty(destination.getDescription())) {
            details.append("\n").append(destination.getDescription());
        }

        if (destination.hasPlannedTrip()) {
            details.append("\nTrip: ")
                    .append(destination.getTripStartDate())
                    .append(" to ")
                    .append(destination.getTripEndDate());
        }

        if (!TextUtils.isEmpty(destination.getTripNotes())) {
            details.append("\nNotes: ").append(destination.getTripNotes());
        }

        Toast.makeText(requireContext(), details.toString(), Toast.LENGTH_LONG).show();
    }
}
