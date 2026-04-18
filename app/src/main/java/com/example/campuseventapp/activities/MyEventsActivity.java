package com.example.campuseventapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campuseventapp.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

public class MyEventsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView emptyText;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_events);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.myEventsRecyclerView);
        emptyText = findViewById(R.id.emptyText);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Bottom nav
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_my_events);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_my_events) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });

        loadMyRegistrations();
    }

    private void loadMyRegistrations() {
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (userId == null) return;

        db.collection("registrations")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(query -> {
                    if (query.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                        return;
                    }

                    emptyText.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    List<MyEventItem> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        items.add(new MyEventItem(
                                doc.getString("eventName"),
                                doc.getString("eventDate"),
                                doc.getString("userName")
                        ));
                    }

                    recyclerView.setAdapter(new MyEventsAdapter(items));
                });
    }

    // Simple data class
    static class MyEventItem {
        String name, date, userName;
        MyEventItem(String name, String date, String userName) {
            this.name = name;
            this.date = date;
            this.userName = userName;
        }
    }

    // Simple inline adapter
    class MyEventsAdapter extends RecyclerView.Adapter<MyEventsAdapter.VH> {
        List<MyEventItem> items;
        MyEventsAdapter(List<MyEventItem> items) { this.items = items; }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.my_event_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            MyEventItem item = items.get(position);
            holder.name.setText(item.name);
            holder.date.setText("📅 " + item.date);
            holder.status.setText("✓ Registered");
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, date, status;
            VH(View v) {
                super(v);
                name = v.findViewById(R.id.myEventName);
                date = v.findViewById(R.id.myEventDate);
                status = v.findViewById(R.id.myEventStatus);
            }
        }
    }
}