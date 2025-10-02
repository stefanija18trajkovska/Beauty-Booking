package com.example.beautybooking;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AppointmentDetailsActivity extends AppCompatActivity {

    private TextView serviceTypeText, dateText;
    private LinearLayout timeSlotContainer;
    private String currentUserEmail;
    private boolean isSeeker;
    private TextView cityText, providerNameText, priceText;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getIntent() == null ||
                getIntent().getStringExtra("service_type") == null ||
                getIntent().getStringExtra("date") == null ||
                getIntent().getStringArrayListExtra("time_slots") == null ||
                getIntent().getStringExtra("user_email") == null ||
                getIntent().getStringExtra("provider_email") == null) {

            Toast.makeText(this, "Недостасуваат податоци за терминот", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_appointment_details);

        serviceTypeText = findViewById(R.id.serviceTypeText);
        dateText = findViewById(R.id.dateText);
        timeSlotContainer = findViewById(R.id.timeSlotContainer);
        cityText = findViewById(R.id.cityText);
        providerNameText = findViewById(R.id.providerNameText);
        priceText = findViewById(R.id.priceText);

        String serviceType = getIntent().getStringExtra("service_type");
        String date = getIntent().getStringExtra("date");
        String providerEmail = getIntent().getStringExtra("provider_email");
        currentUserEmail = getIntent().getStringExtra("user_email");
        ArrayList<String> timeSlots = getIntent().getStringArrayListExtra("time_slots");

        isSeeker = !currentUserEmail.equals(providerEmail);

        serviceTypeText.setText(serviceType);
        dateText.setText(date);

        DatabaseHelper db = new DatabaseHelper(this);

        for (String time : timeSlots) {
            View timeSlotView = LayoutInflater.from(this).inflate(R.layout.time_slot_item, null);
            TextView timeText = timeSlotView.findViewById(R.id.timeText);
            EditText phoneInput = timeSlotView.findViewById(R.id.phoneInput);
            Button reserveButton = timeSlotView.findViewById(R.id.reserveButton);

            timeText.setText(time);
            String[] reservedInfo = db.getSeekerInfo(serviceType, date, time, providerEmail);
            String[] userInfo = db.getUserData(providerEmail); // [name, last_name, user_type]
            String providerName = userInfo != null ? userInfo[0] + " " + userInfo[1] : "Непознат";

            Appointment sample = db.getAppointments(providerEmail).stream()
                    .filter(a -> a.getServiceType().equals(serviceType) && a.getDate().equals(date))
                    .findFirst().orElse(null);

            String city = (sample != null) ? sample.getCity() : "непознато";
            String price = getIntent().getStringExtra("price");
            if (price == null || price.isEmpty()) {
                price = (sample != null) ? sample.getPrice() : "непозната";
            }


            providerNameText.setText(providerName);
            cityText.setText(city);
            priceText.setText(price + " ден.");

            LinearLayout slotLayout = new LinearLayout(this);
            slotLayout.setOrientation(LinearLayout.VERTICAL);
            slotLayout.setPadding(0, 16, 0, 16);
            slotLayout.setBackgroundResource(R.drawable.rounded_background);

            timeSlotView.setBackgroundResource(R.drawable.rounded_border_violet);
            slotLayout.addView(timeSlotView);

            if (!isSeeker) {
                if (reservedInfo != null) {
                    reserveButton.setText("Резервирано од: " + reservedInfo[0]);
                    phoneInput.setText(reservedInfo[1]);
                    phoneInput.setVisibility(View.VISIBLE);
                    phoneInput.setEnabled(false);
                } else {
                    reserveButton.setText("Слободно");
                    phoneInput.setVisibility(View.GONE);

                    Button deleteButton = new Button(this);
                    deleteButton.setText("Избриши");
                    deleteButton.setBackgroundResource(R.drawable.red_button_background);
                    deleteButton.setTextColor(getResources().getColor(android.R.color.white));
                    deleteButton.setOnClickListener(v -> {
                        boolean deleted = db.deleteAppointment(serviceType, date, time, currentUserEmail);
                        if (deleted) {
                            ArrayList<String> remainingTimes = db.getTimeSlotsForAppointment(serviceType, date, currentUserEmail);
                            if (remainingTimes.isEmpty()) {
                                db.deleteAllAppointmentsFor(serviceType, date, currentUserEmail);
                                finish();
                            } else {
                                recreate();
                            }
                            Toast.makeText(this, "Терминот е избришан", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Не може да се избрише (можеби е резервиран)", Toast.LENGTH_SHORT).show();
                        }
                    });

                    slotLayout.addView(deleteButton);
                }

                reserveButton.setEnabled(false);
                phoneInput.setEnabled(false);

            } else {
                if (reservedInfo != null) {
                    if (reservedInfo[0].equals(currentUserEmail)) {
                        reserveButton.setText("Ваша резервација");
                        phoneInput.setText(reservedInfo[1]);
                        phoneInput.setEnabled(false);

                        Button cancelButton = new Button(this);
                        cancelButton.setText("Откажи");
                        cancelButton.setBackgroundResource(R.drawable.red_button_background);
                        cancelButton.setTextColor(getResources().getColor(android.R.color.white));
                        cancelButton.setOnClickListener(v -> {
                            boolean success = db.cancelReservation(serviceType, date, time, currentUserEmail, providerEmail);
                            if (success) {
                                Toast.makeText(this, "Откажано успешно", Toast.LENGTH_SHORT).show();
                                String message = currentUserEmail + " го откажа терминот " + time + " на " + date + " за " + serviceType;
                                db.addNotification(providerEmail, message);
                                recreate();
                            } else {
                                Toast.makeText(this, "Неуспешно откажување", Toast.LENGTH_SHORT).show();
                            }
                        });

                        slotLayout.addView(cancelButton);
                    } else {
                        reserveButton.setEnabled(false);
                        reserveButton.setText("Резервирано");
                        phoneInput.setEnabled(false);
                    }
                } else {
                    reserveButton.setEnabled(true);
                    reserveButton.setText("Резервирај");
                    phoneInput.setVisibility(View.VISIBLE);
                    phoneInput.setEnabled(true);
                    phoneInput.setTextColor(getResources().getColor(android.R.color.white));
                    phoneInput.setBackgroundResource(R.drawable.rounded_border_violet);
                    reserveButton.setBackgroundResource(R.drawable.purple_button);
                    reserveButton.setTextColor(getResources().getColor(android.R.color.white));

                reserveButton.setOnClickListener(v -> {
                    String phone = phoneInput.getText().toString().trim();
                    if (phone.isEmpty()) {
                        Toast.makeText(this, "Внесете број за контакт", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean success = db.reserveAppointment(serviceType, date, time, currentUserEmail, phone, providerEmail);
                    if (success) {
                        Toast.makeText(this, "Успешно резервирано", Toast.LENGTH_SHORT).show();
                        reserveButton.setEnabled(false);
                        reserveButton.setText("Ваша резервација");
                        phoneInput.setEnabled(false);

                        String message = currentUserEmail + " го резервираше терминот " + time + " на " + date + " за " + serviceType;
                        db.addNotification(providerEmail, message);

                    } else {
                        Toast.makeText(this, "Грешка при резервација", Toast.LENGTH_SHORT).show();
                    }
                });
            }

        }

            timeSlotContainer.addView(slotLayout);
        }
    }
}
