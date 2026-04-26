package com.example.travelplanner;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class DestinationViewModel extends ViewModel {
    private final MutableLiveData<ArrayList<Destination>> destinations = new MutableLiveData<>(new ArrayList<>());

    public LiveData<ArrayList<Destination>> getDestinations() { return destinations; }

    public void addDestination(Destination d) {
        ArrayList<Destination> list = getCurrentDestinations();
        list.add(d);
        destinations.setValue(list);
    }

    public void toggleFavorite(String id) {
        ArrayList<Destination> list = getCurrentDestinations();
        for (Destination d : list) {
            if (d.getId().equals(id)) {
                d.setFavorite(!d.isFavorite());
                break;
            }
        }
        destinations.setValue(list);
    }

    public void saveTrip(String id, String start, String end, String notes) {
        ArrayList<Destination> list = getCurrentDestinations();
        for (Destination d : list) {
            if (d.getId().equals(id)) {
                d.setTrip(start, end, notes);
                break;
            }
        }
        destinations.setValue(list);
    }

    public void deleteDestination(String id) {
        ArrayList<Destination> list = getCurrentDestinations();
        list.removeIf(d -> d.getId().equals(id));
        destinations.setValue(list);
    }

    public List<Destination> getFavoriteDestinations() {
        List<Destination> list = getCurrentDestinations();
        List<Destination> favs = new ArrayList<>();
        for (Destination d : list) {
            if (d.isFavorite()) {
                favs.add(d);
            }
        }
        return favs;
    }

    private ArrayList<Destination> getCurrentDestinations() {
        ArrayList<Destination> current = destinations.getValue();
        return current == null ? new ArrayList<>() : new ArrayList<>(current);
    }
}
