package com.example.beautybooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ProviderDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton addAppointmentButton;
    AppointmentAdapter adapter;
    DatabaseHelper databaseHelper;
    String providerEmail;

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
            popup.getMenuInflater().inflate(R.menu.menu_provider_popup, popup.getMenu());

            popup.setOnMenuItemClickListener(menuItem -> {
                if (menuItem.getItemId() == R.id.action_notifications) {
                    Intent intent = new Intent(this, NotificationsActivity.class);
                    intent.putExtra("email", providerEmail);
                    startActivity(intent);
                    return true;
                } else if (menuItem.getItemId() == R.id.action_logout) {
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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_dashboard);

        Toolbar toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);

        providerEmail = getIntent().getStringExtra("email");
        if (providerEmail == null) {
            Toast.makeText(this, "Недостасува email", Toast.LENGTH_SHORT).show();

            return;
        }

        recyclerView = findViewById(R.id.appointmentsRecyclerView);
        addAppointmentButton = findViewById(R.id.addAppointmentButton);
        databaseHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Appointment> appointments = databaseHelper.getAppointments(providerEmail);
        adapter = new AppointmentAdapter(this, appointments, true, providerEmail);
        recyclerView.setAdapter(adapter);

        addAppointmentButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProviderDashboardActivity.this, AddAppointmentActivity.class);
            intent.putExtra("email", providerEmail);
            startActivityForResult(intent, 1);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            refreshAppointments();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAppointments();
    }

    private void refreshAppointments() {
        databaseHelper.deletePastAppointments();
        List<Appointment> appointments = databaseHelper.getAppointments(providerEmail);
        adapter.updateData(appointments);
    }
}
