package com.example.campuseventapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.campuseventapp.R;
import com.example.campuseventapp.adapters.EventAdapter;
import com.example.campuseventapp.models.EventModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EventAdapter eventAdapter;
    List<EventModel> eventList;        // full list from Firestore
    List<EventModel> filteredList;     // list shown in RecyclerView
    RecyclerView recyclerView;
    EditText searchBar;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 🔽 ADD THIS BLOCK HERE
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;

            } else if (id == R.id.nav_my_events) {
                startActivity(new Intent(this, MyEventsActivity.class));
                overridePendingTransition(0, 0);
                return true;

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });
        // 🔼 END HERE

        recyclerView = findViewById(R.id.eventRecyclerView);
        searchBar = findViewById(R.id.searchBar);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventList = new ArrayList<>();
        filteredList = new ArrayList<>();
        eventAdapter = new EventAdapter(filteredList);
        recyclerView.setAdapter(eventAdapter);

        db = FirebaseFirestore.getInstance();

// ADD THESE 5 LINES RIGHT HERE
        android.widget.TextView greeting = findViewById(R.id.greetingText);
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null) {
            greeting.setText("👋 Hello, " + user.getDisplayName() + "!");
        }

        loadEventsFromFirestore();

        // Search logic
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterEvents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    private void loadEventsFromFirestore() {
        db.collection("events")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Log.d("EVENT", "name=" + doc.getString("name") + " id=" + doc.getId());
                        EventModel event = new EventModel(
                                doc.getId(), // ← ADD THIS as first parameter
                                doc.getString("name"),
                                doc.getString("date"),
                                doc.getString("venue"),
                                doc.getString("organizer"),
                                doc.getLong("seats") != null ? doc.getLong("seats").intValue() : 0,
                                doc.getLong("registeredCount") != null ? doc.getLong("registeredCount").intValue() : 0
                        );
                        eventList.add(event);
                    }
                    filteredList.clear();
                    filteredList.addAll(eventList);
                    eventAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterEvents(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(eventList);
        } else {
            String lower = query.toLowerCase();
            for (EventModel event : eventList) {
                if (event.getName().toLowerCase().contains(lower)
                        || event.getVenue().toLowerCase().contains(lower)
                        || event.getOrganizer().toLowerCase().contains(lower)) {
                    filteredList.add(event);
                }
            }
        }
        eventAdapter.notifyDataSetChanged();
    }
}