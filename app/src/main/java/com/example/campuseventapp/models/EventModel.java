package com.example.campuseventapp.models;

import android.util.Log;

public class EventModel {

    String eventId;
    String name;
    String date;
    String venue;
    String organizer;
    int seats;
    int registeredCount;

    public EventModel(String eventId, String name, String date, String venue, String organizer, int seats, int registeredCount) {
        this.eventId = eventId;
        this.name = (name != null && !name.isEmpty()) ? name : "Tech Talk 2026";
        this.date = date;
        this.venue = venue;
        this.organizer = organizer;
        this.seats = seats;
        this.registeredCount = registeredCount;
        Log.d("EVENT", "EventModel initialized: " + this.name);
    }

    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getVenue() { return venue; }
    public String getOrganizer() { return organizer; }
    public int getSeats() { return seats; }
    public int getRegisteredCount() { return registeredCount; }

}