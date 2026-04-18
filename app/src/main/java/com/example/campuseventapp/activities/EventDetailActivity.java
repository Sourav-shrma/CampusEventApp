package com.example.campuseventapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campuseventapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EventDetailActivity extends AppCompatActivity {

    TextView eventTitle, eventDescription;
    Button registerButton, locationButton;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        eventTitle = findViewById(R.id.eventTitle);
        eventDescription = findViewById(R.id.eventDescription);
        registerButton = findViewById(R.id.registerButton);
        locationButton = findViewById(R.id.locationButton);

        String name = getIntent().getStringExtra("name");
        String date = getIntent().getStringExtra("date");
        String venue = getIntent().getStringExtra("venue");
        String eventId = getIntent().getStringExtra("eventId");

        if (name != null) eventTitle.setText(name);
        eventDescription.setText("Date: " + date + "\nVenue: " + venue);

        // Check if already registered
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        if (userId != null && eventId != null) {
            db.collection("registrations")
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("eventId", eventId)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (!query.isEmpty()) {
                            registerButton.setText("✓ Already Registered");
                            registerButton.setEnabled(false);
                        }
                    });
        }

        registerButton.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (eventId == null) {
                Toast.makeText(this, "Event error, try again", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save registration to Firestore
            Map<String, Object> registration = new HashMap<>();
            registration.put("userId", mAuth.getCurrentUser().getUid());
            registration.put("userName", mAuth.getCurrentUser().getDisplayName());
            registration.put("eventId", eventId);
            registration.put("eventName", name);
            registration.put("eventDate", date);
            registration.put("registeredAt", System.currentTimeMillis());

            db.collection("registrations")
                    .add(registration)
                    .addOnSuccessListener(ref -> {
                        // Open ticket screen instead of just a toast
                        Intent ticketIntent = new Intent(this, TicketActivity.class);
                        ticketIntent.putExtra("eventName", name);
                        ticketIntent.putExtra("eventDate", date);
                        ticketIntent.putExtra("eventVenue", venue);
                        ticketIntent.putExtra("userName", mAuth.getCurrentUser().getDisplayName());
                        ticketIntent.putExtra("userId", mAuth.getCurrentUser().getUid());
                        ticketIntent.putExtra("eventId", eventId);
                        startActivity(ticketIntent);

                        registerButton.setText("✓ Already Registered");
                        registerButton.setEnabled(false);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        locationButton.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + venue);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}