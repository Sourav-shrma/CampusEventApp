package com.example.campuseventapp.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "registrations",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Event.class,
                        parentColumns = "id",
                        childColumns = "eventId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index(value = {"userId", "eventId"}, unique = true)}
)
public class Registration {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;
    public long eventId;
    public String registrationDate;
    public String status;
}