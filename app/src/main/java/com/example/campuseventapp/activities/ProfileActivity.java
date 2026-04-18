package com.example.campuseventapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campuseventapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();

        TextView tvName = findViewById(R.id.tvUserName);
        TextView tvEmail = findViewById(R.id.tvUserEmail);
        TextView tvInfoName = findViewById(R.id.tvInfoName);
        TextView tvInfoEmail = findViewById(R.id.tvInfoEmail);
        TextView tvMemberSince = findViewById(R.id.tvMemberSince);
        TextView tvAvatar = findViewById(R.id.tvAvatarInitial);
        TextView tvRegisteredCount = findViewById(R.id.tvRegisteredCount);
        Button btnLogout = findViewById(R.id.btnLogout);

        if (user != null) {
            String name = user.getDisplayName() != null ? user.getDisplayName() : "Student";
            String email = user.getEmail() != null ? user.getEmail() : "";

            tvName.setText(name);
            tvEmail.setText(email);
            tvInfoName.setText(name);
            tvInfoEmail.setText(email);
            tvAvatar.setText(String.valueOf(name.charAt(0)).toUpperCase());

            // Member since date
            long createdAt = user.getMetadata().getCreationTimestamp();
            String date = new SimpleDateFormat("MMM yyyy", Locale.getDefault())
                    .format(new Date(createdAt));
            tvMemberSince.setText(date);

            // Count registered events from Firestore
            db.collection("registrations")
                    .whereEqualTo("userId", user.getUid())
                    .get()
                    .addOnSuccessListener(query -> {
                        tvRegisteredCount.setText(String.valueOf(query.size()));
                    });
        }

        Button btnAdmin = findViewById(R.id.btnAdmin);
        String adminEmail = "sourav.sharma.prof@gmail.com"; // your email
        if (user != null && adminEmail.equals(user.getEmail())) {
            btnAdmin.setVisibility(View.VISIBLE);
            btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));
        } else {
            btnAdmin.setVisibility(View.GONE);
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
