package com.example.campuseventapp.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campuseventapp.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class TicketActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        String eventName = getIntent().getStringExtra("eventName");
        String eventDate = getIntent().getStringExtra("eventDate");
        String eventVenue = getIntent().getStringExtra("eventVenue");
        String userName = getIntent().getStringExtra("userName");
        String userId = getIntent().getStringExtra("userId");
        String eventId = getIntent().getStringExtra("eventId");

        ((TextView) findViewById(R.id.ticketEventName)).setText(eventName);
        ((TextView) findViewById(R.id.ticketEventDate)).setText("📅 " + eventDate);
        ((TextView) findViewById(R.id.ticketUserName)).setText(userName);
        ((TextView) findViewById(R.id.ticketVenue)).setText(eventVenue);

        // Generate QR code
        String qrContent = "Event: " + eventName +
                "\nDate: " + eventDate +
                "\nVenue: " + eventVenue +
                "\nAttendee: " + userName +
                "\nID: " + userId +
                "\nRef: " + eventId;

        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(qrContent, BarcodeFormat.QR_CODE, 400, 400);
            ((ImageView) findViewById(R.id.qrCodeImage)).setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }

        ((Button) findViewById(R.id.btnBackHome)).setOnClickListener(v -> {
            finish();
        });
    }
}