package com.example.beautybooking;


import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DatabaseHelper db;
    String providerEmail;
    NotificationAdapter adapter;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        recyclerView = findViewById(R.id.notificationsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        providerEmail = getIntent().getStringExtra("email");
        String providerEmail = getIntent().getStringExtra("email");

        db = new DatabaseHelper(this);
        if (providerEmail == null) {
            Toast.makeText(this, "Недостасува email", Toast.LENGTH_SHORT).show();

            return;
        }

        List<Notification> list = db.getNotifications(providerEmail);
        adapter = new NotificationAdapter(this, list);
        recyclerView.setAdapter(adapter);
    }
}
