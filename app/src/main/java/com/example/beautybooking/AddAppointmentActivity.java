package com.example.beautybooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddAppointmentActivity extends AppCompatActivity {

    private Spinner spServiceType;
    private EditText appointmentDateInput, priceInput;
    private EditText cityInput, providerNameInput;
    private LinearLayout timeSlotContainer;
    private Button addTimeSlotButton, postAppointmentButton;
    private final List<EditText> timeSlotInputs = new ArrayList<>();

    private String providerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_appointment);


        providerEmail = getIntent().getStringExtra("email");
        spServiceType = findViewById(R.id.spServiceType);


        Spinner spinner = findViewById(R.id.spServiceType);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                getResources().getStringArray(R.array.service_types)
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = (TextView) view;


                tv.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;


                tv.setTextColor(Color.BLACK);
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(0);

        spServiceType.setAdapter(adapter);

        spServiceType        = findViewById(R.id.spServiceType);
        appointmentDateInput = findViewById(R.id.appointmentDate);
        priceInput           = findViewById(R.id.price);
        cityInput            = findViewById(R.id.city);
        providerNameInput    = findViewById(R.id.providerName);
        timeSlotContainer    = findViewById(R.id.timeSlotContainer);
        addTimeSlotButton    = findViewById(R.id.addTimeSlotButton);
        postAppointmentButton= findViewById(R.id.postAppointmentButton);

        appointmentDateInput.setOnClickListener(v -> showDatePicker());
        addTimeSlotButton.setOnClickListener(v -> addTimeSlotInput());
        postAppointmentButton.setOnClickListener(v -> saveAppointment());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    appointmentDateInput.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void addTimeSlotInput() {
        EditText timeInput = new EditText(this);
        timeInput.setHint("Пр. 13:00");
        timeInput.setHintTextColor(Color.parseColor("#CCCCCC"));
        timeInput.setTextColor(Color.WHITE);
        timeInput.setBackground(ContextCompat.getDrawable(this, R.drawable.rounded_input));
        timeInput.setFocusable(false);
        timeInput.setClickable(true);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 16, 0, 0);
        timeInput.setLayoutParams(params);

        timeInput.setPadding(24, 24, 24, 24);
        timeInput.setTextSize(16);

        timeInput.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePicker = new TimePickerDialog(
                    AddAppointmentActivity.this,
                    (view, hourOfDay, minute1) -> {
                        // Форматирање HH:mm
                        String formattedTime = String.format("%02d:%02d", hourOfDay, minute1);
                        timeInput.setText(formattedTime);
                    },
                    hour, minute, true
            );
            timePicker.show();
        });

        timeSlotContainer.addView(timeInput);
        timeSlotInputs.add(timeInput);
    }


    private void saveAppointment() {
        String serviceType = String.valueOf(spServiceType.getSelectedItem());
        String date        = appointmentDateInput.getText().toString().trim();
        String price       = priceInput.getText().toString().trim();
        String city        = cityInput.getText().toString().trim();
        String providerName= providerNameInput.getText().toString().trim();

        if ("— Избери услуга —".equals(serviceType)) {
            Toast.makeText(this, "Изберете тип на услуга", Toast.LENGTH_SHORT).show();
            return;
        }

        if (date.isEmpty() || price.isEmpty() || city.isEmpty() || providerName.isEmpty() || timeSlotInputs.isEmpty()) {
            Toast.makeText(this, "Пополнете ги сите полиња", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper db = new DatabaseHelper(this);
        boolean success = true;

        for (EditText timeInput : timeSlotInputs) {
            String time = timeInput.getText().toString().trim();
            if (!time.isEmpty()) {
                if (!time.matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
                    Toast.makeText(this, "Час во формат HH:mm (пр. 13:00)", Toast.LENGTH_SHORT).show();
                    success = false;
                    break;
                }

                boolean inserted = db.insertAppointment(
                        providerEmail,
                        serviceType,
                        date,
                        time,
                        city,
                        providerName,
                        price
                );
                if (!inserted) {
                    success = false;
                    break;
                }
            }
        }

        if (success) {
            Toast.makeText(this, "Терминот е успешно објавен", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Грешка при зачувување на термин", Toast.LENGTH_SHORT).show();
        }
    }
}
