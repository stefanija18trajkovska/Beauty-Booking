package com.example.beautybooking;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SeekerDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    SearchView searchView;
    AppointmentAdapter adapter;
    List<Appointment> fullList;
    DatabaseHelper databaseHelper;
    String userEmail;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_menu) {
            View menuIcon = findViewById(R.id.action_menu);
            if (menuIcon == null) {
                menuIcon = findViewById(android.R.id.home);
            }

            PopupMenu popup = new PopupMenu(this, menuIcon);
            popup.getMenuInflater().inflate(R.menu.menu_seeker_popup, popup.getMenu());

            popup.setOnMenuItemClickListener(menuItem -> {
                if (menuItem.getItemId() == R.id.action_logout) {
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    return true;
                }
                return false;
            });

            popup.show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean safeEq(String x, String y) {
        return (x == null && y == null) || (x != null && x.equals(y));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seeker_dashboard);

        Toolbar toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);

        userEmail = getIntent().getStringExtra("email");

        if (userEmail == null) {
            Toast.makeText(this, "Недостасува емаил за најавениот корисник", Toast.LENGTH_LONG).show();
            finish();
            return;
        }



        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.seekerRecyclerView);
        searchView = findViewById(R.id.searchView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHintTextColor(Color.parseColor("#888888"));



        fullList = databaseHelper.getAvailableAppointments(userEmail);
        if (fullList == null) fullList = new ArrayList<>();

        databaseHelper.deletePastAppointments();
        List<Appointment> reservedList = databaseHelper.getReservedAppointments(userEmail);
        if (reservedList == null) reservedList = new ArrayList<>();

        for (Appointment a : fullList) {
            for (Appointment r : reservedList) {
                if (safeEq(a.getServiceType(), r.getServiceType()) &&
                        safeEq(a.getDate(), r.getDate()) &&
                        safeEq(a.getProviderEmail(), r.getProviderEmail()) &&
                        a.getTimeSlots() != null &&
                        r.getTime() != null &&
                        a.getTimeSlots().contains(r.getTime())) {
                    a.setReserved(true);
                }
            }
        }




        Collections.sort(fullList, (a1, a2) -> {
            int free1 = a1.getTimeSlots().size() - a1.getReservedTimes().size();
            int free2 = a2.getTimeSlots().size() - a2.getReservedTimes().size();
            int byFree = Integer.compare(free2, free1);
            if (byFree != 0) return byFree;

            int byDate = String.valueOf(a1.getDate()).compareTo(String.valueOf(a2.getDate()));
            if (byDate != 0) return byDate;
            return String.valueOf(a1.getServiceType()).compareTo(String.valueOf(a2.getServiceType()));
        });


        adapter = new AppointmentAdapter(this, fullList, true, userEmail);
        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { return false; }
            @Override public boolean onQueryTextChange(String newText) {
                List<Appointment> filtered = new ArrayList<>();
                String query = newText == null ? "" : newText.toLowerCase();

                for (Appointment a : fullList) {
                    String date = a.getDate() == null ? "" : a.getDate().toLowerCase();
                    String city = a.getCity() == null ? "" : a.getCity().toLowerCase();
                    if (date.contains(query) || city.contains(query)) filtered.add(a);
                }
                adapter.updateData(filtered);
                return true;
            }

        });
        Button myReservationsButton = findViewById(R.id.myReservationsButton);
        myReservationsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyReservationActivity.class);
            intent.putExtra("email", userEmail);
            startActivity(intent);
        });

    }

    private void checkForTomorrowReminder() {
        if (databaseHelper.hasAppointmentTomorrow(userEmail)) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Потсетник")
                    .setMessage("Имаш резервиран термин за утре!")
                    .setPositiveButton("Во ред", null)
                    .show();
        }
    }

}
