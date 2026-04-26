package com.example.travelplanner;

import java.io.Serializable;
import java.util.UUID;

public class Destination implements Serializable {
    private String id;
    private String name;
    private String country;
    private String description;
    private boolean favorite;

    private String tripStartDate;
    private String tripEndDate;
    private String tripNotes;

    public Destination(String name, String country, String description) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.country = country;
        this.description = description;
        this.favorite = false;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public String getDescription() { return description; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getTripStartDate() { return tripStartDate; }
    public String getTripEndDate() { return tripEndDate; }
    public String getTripNotes() { return tripNotes; }

    public boolean hasPlannedTrip() {
        return tripStartDate != null && !tripStartDate.trim().isEmpty()
                && tripEndDate != null && !tripEndDate.trim().isEmpty();
    }

    public void setTrip(String start, String end, String notes) {
        this.tripStartDate = start;
        this.tripEndDate = end;
        this.tripNotes = notes;
    }
}
