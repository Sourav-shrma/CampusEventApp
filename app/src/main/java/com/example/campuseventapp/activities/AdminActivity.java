package com.example.campuseventapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campuseventapp.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;

public class AdminActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText etName, etDate, etVenue, etOrganizer, etSeats;
    Button btnAddEvent;
    RecyclerView recyclerView;
    List<Map<String, Object>> eventList = new ArrayList<>();
    List<String> eventIds = new ArrayList<>();
    AdminEventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Panel");
        }

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etEventName);
        etDate = findViewById(R.id.etEventDate);
        etVenue = findViewById(R.id.etEventVenue);
        etOrganizer = findViewById(R.id.etEventOrganizer);
        etSeats = findViewById(R.id.etEventSeats);
        btnAddEvent = findViewById(R.id.btnAddEvent);
        recyclerView = findViewById(R.id.adminEventList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminEventAdapter();
        recyclerView.setAdapter(adapter);

        loadEvents();

        btnAddEvent.setOnClickListener(v -> addEvent());
    }

    private void addEvent() {
        String name = etName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String venue = etVenue.getText().toString().trim();
        String organizer = etOrganizer.getText().toString().trim();
        String seatsStr = etSeats.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty() || venue.isEmpty() || organizer.isEmpty() || seatsStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Map<String, Object> event = new HashMap<>();
            event.put("name", name);
            event.put("date", date);
            event.put("venue", venue);
            event.put("organizer", organizer);
            event.put("seats", Long.parseLong(seatsStr));
            event.put("registeredCount", 0);

            db.collection("events").add(event)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Event added!", Toast.LENGTH_SHORT).show();
                        etName.setText("");
                        etDate.setText("");
                        etVenue.setText("");
                        etOrganizer.setText("");
                        etSeats.setText("");
                        loadEvents();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Seats must be a number", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadEvents() {
        db.collection("events").get()
                .addOnSuccessListener(query -> {
                    eventList.clear();
                    eventIds.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        eventList.add(doc.getData());
                        eventIds.add(doc.getId());
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    class AdminEventAdapter extends RecyclerView.Adapter<AdminEventAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.admin_event_item, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Map<String, Object> event = eventList.get(position);
            Object name = event.get("name");
            Object date = event.get("date");
            
            holder.tvName.setText(name != null ? name.toString() : "");
            holder.tvDate.setText(date != null ? date.toString() : "");

            holder.btnDelete.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    String id = eventIds.get(currentPos);
                    db.collection("events").document(id).delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(AdminActivity.this, "Event deleted!", Toast.LENGTH_SHORT).show();
                                loadEvents();
                            });
                }
            });
        }

        @Override
        public int getItemCount() { return eventList.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvDate;
            Button btnDelete;
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.adminEventName);
                tvDate = v.findViewById(R.id.adminEventDate);
                btnDelete = v.findViewById(R.id.btnDeleteEvent);
            }
        }
    }
}
