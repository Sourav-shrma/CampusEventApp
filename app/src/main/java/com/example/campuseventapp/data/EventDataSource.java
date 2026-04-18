package com.example.campuseventapp.data;

import com.example.campuseventapp.models.EventModel;
import java.util.ArrayList;
import java.util.List;

public class EventDataSource {

    public static List<EventModel> getEvents() {
        List<EventModel> events = new ArrayList<>();

        events.add(new EventModel("hackathon2026", "Hackathon 2026", "12 April", "Seminar Hall", "Tech Club", 50, 0));
        events.add(new EventModel("debate2026", "Debate Competition", "15 April", "Auditorium", "Literary Club", 100, 0));
        events.add(new EventModel("codingworkshop", "Coding Workshop", "20 April", "Lab 3", "CSE Department", 40, 0));
        events.add(new EventModel("culturalfest", "Cultural Fest", "25 April", "Main Ground", "Student Council", 200, 0));

        return events;
    }
}