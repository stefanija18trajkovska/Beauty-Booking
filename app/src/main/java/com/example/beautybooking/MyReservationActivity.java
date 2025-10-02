package com.example.beautybooking;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AppCompatActivity;


import java.util.List;

public class MyReservationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AppointmentAdapter adapter;
    private List<Appointment> myAppointments;
    private String seekerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        seekerEmail = getIntent().getStringExtra("email");
        recyclerView = findViewById(R.id.recyclerMyReservations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        DatabaseHelper db = new DatabaseHelper(this);
        myAppointments = db.getAppointmentsReservedBySeeker(seekerEmail);

        adapter = new AppointmentAdapter(this, myAppointments, true, seekerEmail);
        recyclerView.setAdapter(adapter);
    }
}

