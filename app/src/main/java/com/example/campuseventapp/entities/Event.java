package com.example.campuseventapp.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String description;
    public String date;
    public String time;
    public String venue;
    public String organizer;
    public String category;
    public int maxParticipants;
    public int currentParticipants;
    public String imageUrl;
}