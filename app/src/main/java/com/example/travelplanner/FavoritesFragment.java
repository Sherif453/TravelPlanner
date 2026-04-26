package com.example.travelplanner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FavoritesFragment extends Fragment {

    private FavoritesAdapter adapter;
    private DestinationViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(DestinationViewModel.class);

        RecyclerView rv = view.findViewById(R.id.listFavorites);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new FavoritesAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        viewModel.getDestinations().observe(getViewLifecycleOwner(), list ->
                adapter.updateList(viewModel.getFavoriteDestinations()));

        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        return view;
    }
}
