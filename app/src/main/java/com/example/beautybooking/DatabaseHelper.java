package com.example.beautybooking;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String databaseName = "Signup.db";

    public DatabaseHelper(@Nullable Context context) {
        super(context, databaseName, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS allusers (" +
                "email TEXT PRIMARY KEY, " +
                "password TEXT, " +
                "name TEXT, " +
                "last_name TEXT, " +
                "user_type TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS appointments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "provider_email TEXT, " +
                "service_type TEXT, " +
                "date TEXT, " +
                "time TEXT," +
                "city TEXT," +
                "provider_name TEXT, " +
                "price TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS reserved_appointments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "service_type TEXT, " +
                "date TEXT, " +
                "time TEXT, " +
                "provider_email TEXT, " +
                "seeker_email TEXT, " +
                "contact_phone TEXT)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_reservations_unique " +
                "ON reserved_appointments(service_type, date, time, provider_email)");
        db.execSQL("CREATE TABLE IF NOT EXISTS notifications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "provider_email TEXT, " +
                "message TEXT, " +
                "timestamp TEXT)");


    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE reserved_appointments ADD COLUMN provider_email TEXT");


            db.execSQL(
                    "UPDATE reserved_appointments " +
                            "SET provider_email = (" +
                            "  SELECT a.provider_email FROM appointments a " +
                            "  WHERE a.service_type = reserved_appointments.service_type " +
                            "    AND a.date = reserved_appointments.date " +
                            "    AND a.time = reserved_appointments.time " +
                            "  LIMIT 1" +                      // за да избегнеш „more than one row“ ако има дупликати
                            ") " +
                            "WHERE provider_email IS NULL"
            );

            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_reservations_unique " +
                    "ON reserved_appointments(service_type, date, time, provider_email)");
        }
    }



    public Boolean insertData(String email, String password, String name, String lastName, String userType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("email", email);
        cv.put("password", password);
        cv.put("name", name);
        cv.put("last_name", lastName);
        cv.put("user_type", userType);
        long result = db.insert("allusers", null, cv);
        return result != -1;
    }

    public Boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM allusers WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean checkEmailPassword(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM allusers WHERE email = ? AND password = ?", new String[]{email, password});
        boolean match = cursor.getCount() > 0;
        cursor.close();
        return match;
    }

    public String[] getUserData(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name, last_name, user_type FROM allusers WHERE email = ?", new String[]{email});

        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            String lastName = cursor.getString(1);
            String userType = cursor.getString(2);
            cursor.close();
            return new String[]{name, lastName, userType};
        }

        cursor.close();
        return null;
    }

    public boolean insertAppointment(String providerEmail, String serviceType, String date, String time, String city, String providerName, String price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("provider_email", providerEmail);
        values.put("service_type", serviceType);
        values.put("date", date);
        values.put("time", time);
        values.put("city", city);
        values.put("provider_name", providerName);
        values.put("price", price);
        long result = db.insert("appointments", null, values);
        return result != -1;
    }


    public List<Appointment> getAppointments(String providerEmail) {
        Map<String, Appointment> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM appointments WHERE provider_email = ?", new String[]{providerEmail});

        if (cursor.moveToFirst()) {
            do {
                String serviceType = cursor.getString(cursor.getColumnIndexOrThrow("service_type"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                String providerName = cursor.getString(cursor.getColumnIndexOrThrow("provider_name"));
                String city = cursor.getString(cursor.getColumnIndexOrThrow("city"));
                String provider = cursor.getString(cursor.getColumnIndexOrThrow("provider_email"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));


                String key = serviceType + "|" + date;

                if (!map.containsKey(key)) {
                    Appointment a = new Appointment(serviceType, date, time, provider);
                    a.setTimeSlots(new ArrayList<>());
                    a.setProviderName(providerName);
                    a.setCity(city);
                    a.setPrice(price);
                    map.put(key, a);
                }

                map.get(key).getTimeSlots().add(time);

                Appointment a = map.get(key);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < a.getTimeSlots().size(); i++) {
                    sb.append(a.getTimeSlots().get(i));
                    if (i != a.getTimeSlots().size() - 1) sb.append(", ");
                }
                a.setTime(sb.toString());
                if (isTimeSlotReserved(serviceType, date, time, providerEmail)) {
                    a.addReservedTime(time);
                }



            } while (cursor.moveToNext());
        }

        cursor.close();
        return new ArrayList<>(map.values());
    }


    public ArrayList<String> getTimeSlotsForAppointment(String serviceType, String date, String providerEmail) {
        ArrayList<String> times = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT time FROM appointments WHERE service_type = ? AND date = ? AND provider_email = ?",
                new String[]{serviceType, date, providerEmail});
        if (cursor.moveToFirst()) {
            do {
                times.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return times;
    }

    public boolean reserveAppointment(String serviceType, String date, String time, String seekerEmail, String phone, String providerEmail) {
        SQLiteDatabase db = this.getWritableDatabase();

        if (isTimeSlotReserved(serviceType, date, time, providerEmail)) return false;

        ContentValues values = new ContentValues();
        values.put("service_type", serviceType);
        values.put("date", date);
        values.put("time", time);
        values.put("provider_email", providerEmail);
        values.put("seeker_email", seekerEmail);
        values.put("contact_phone", phone);

        long result = db.insert("reserved_appointments", null, values);
        return result != -1;
    }

    public boolean isTimeSlotReserved(String serviceType, String date, String time, String providerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM reserved_appointments " +
                        "WHERE service_type = ? AND date = ? AND time = ? AND provider_email = ?",
                new String[]{serviceType, date, time, providerEmail}
        );
        boolean taken = cursor.moveToFirst();
        cursor.close();
        return taken;
    }


    public List<Appointment> getAvailableAppointments(String currentUserEmail) {
        Map<String, Appointment> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM appointments WHERE provider_email != ?",
                new String[]{currentUserEmail}
        );

        if (cursor.moveToFirst()) {
            do {
                String serviceType = cursor.getString(cursor.getColumnIndexOrThrow("service_type"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                String providerEmail = cursor.getString(cursor.getColumnIndexOrThrow("provider_email"));
                String city = cursor.getString(cursor.getColumnIndexOrThrow("city"));
                String providerName = cursor.getString(cursor.getColumnIndexOrThrow("provider_name")); // Ново поле
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));


                String key = serviceType + "|" + date + "|" + providerEmail;

                if (!map.containsKey(key)) {
                    Appointment a = new Appointment(serviceType, date, "", providerEmail);
                    a.setTimeSlots(new ArrayList<>());
                    a.setCity(city);
                    a.setProviderName(providerName);
                    a.setTime(time);
                    a.setPrice(price);
                    map.put(key, a);
                }


                map.get(key).getTimeSlots().add(time);
                Appointment a = map.get(key);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < a.getTimeSlots().size(); i++) {
                    sb.append(a.getTimeSlots().get(i));
                    if (i != a.getTimeSlots().size() - 1) sb.append(", ");
                }
                a.setTime(sb.toString());
                if (isTimeSlotReserved(serviceType, date, time, providerEmail)) {
                    a.addReservedTime(time);
                }




            } while (cursor.moveToNext());
        }

        cursor.close();
        return new ArrayList<>(map.values());
    }


    public String[] getSeekerInfo(String serviceType, String date, String time, String providerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT seeker_email, contact_phone FROM reserved_appointments " +
                        "WHERE service_type = ? AND date = ? AND time = ? AND provider_email = ?",
                new String[]{serviceType, date, time, providerEmail}
        );

        if (cursor.moveToFirst()) {
            String email = cursor.getString(0);
            String phone = cursor.getString(1);
            cursor.close();
            return new String[]{email, phone};
        }
        cursor.close();
        return null;
    }


    public List<Appointment> getReservedAppointments(String seekerEmail) {
        List<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT service_type, date, time, provider_email " +
                        "FROM reserved_appointments WHERE seeker_email = ?",
                new String[]{seekerEmail}
        );

        if (cursor.moveToFirst()) {
            do {
                String serviceType = cursor.getString(0);
                String date        = cursor.getString(1);
                String time        = cursor.getString(2);
                String provider    = cursor.getString(3);
                list.add(new Appointment(serviceType, date, time, provider));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }



    public boolean cancelReservation(String serviceType, String date, String time,
                                     String seekerEmail, String providerEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = db.delete(
                "reserved_appointments",
                "service_type = ? AND date = ? AND time = ? AND seeker_email = ? AND provider_email = ?",
                new String[]{serviceType, date, time, seekerEmail, providerEmail} // ← правилен редослед
        );
        return deleted > 0;
    }



    public boolean deleteAppointment(String serviceType, String date, String time, String providerEmail) {
        if (isTimeSlotReserved(serviceType, date, time, providerEmail)) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = db.delete("appointments",
                "service_type = ? AND date = ? AND time = ? AND provider_email = ?",
                new String[]{serviceType, date, time, providerEmail});
        return deleted > 0;
    }




    public boolean deleteAllAppointmentsFor(String serviceType, String date, String providerEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("appointments", "service_type=? AND date=? AND provider_email=?",
                new String[]{serviceType, date, providerEmail});
        return rows > 0;
    }

    public boolean hasAppointmentsForDate(String date, String providerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM appointments WHERE date=? AND provider_email=?", new String[]{date, providerEmail});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public void deletePastAppointments() {
        SQLiteDatabase db = this.getWritableDatabase();
        Date today = new Date();


        Cursor cursor1 = db.rawQuery("SELECT * FROM appointments", null);

        if (cursor1.moveToFirst()) {
            do {
                @SuppressLint("Range") String dateStr = cursor1.getString(cursor1.getColumnIndex("date"));
                try {
                    Date appointmentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr);

                    if (appointmentDate.before(today)) {
                        @SuppressLint("Range") String providerEmail = cursor1.getString(cursor1.getColumnIndex("provider_email"));
                        @SuppressLint("Range") String serviceType = cursor1.getString(cursor1.getColumnIndex("service_type"));
                        @SuppressLint("Range") String time = cursor1.getString(cursor1.getColumnIndex("time"));

                        db.delete("appointments", "date = ? AND time = ? AND provider_email = ? AND service_type = ?", new String[]{dateStr, time, providerEmail, serviceType});
                    }

                } catch (ParseException e) {
                    e.printStackTrace();
                }
            } while (cursor1.moveToNext());
        }
        cursor1.close();


        Cursor cursor2 = db.rawQuery("SELECT * FROM reserved_appointments", null);

        if (cursor2.moveToFirst()) {
            do {
                @SuppressLint("Range") String dateStr = cursor2.getString(cursor2.getColumnIndex("date"));
                try {
                    Date appointmentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr);

                    if (appointmentDate.before(today)) {
                        @SuppressLint("Range") String providerEmail = cursor2.getString(cursor2.getColumnIndex("provider_email"));
                        @SuppressLint("Range") String serviceType = cursor2.getString(cursor2.getColumnIndex("service_type"));
                        @SuppressLint("Range") String time = cursor2.getString(cursor2.getColumnIndex("time"));

                        db.delete("reserved_appointments", "date = ? AND time = ? AND provider_email = ? AND service_type = ?", new String[]{dateStr, time, providerEmail, serviceType});
                    }

                } catch (ParseException e) {
                    e.printStackTrace();
                }
            } while (cursor2.moveToNext());
        }
        cursor2.close();

        db.close();
    }

    public boolean hasAppointmentTomorrow(String seekerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        String tomorrow = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.getTime());

        Cursor cursor = db.rawQuery("SELECT * FROM reserved_appointments WHERE date = ? AND seeker_email = ?", new String[]{tomorrow, seekerEmail});

        boolean hasAppointment = cursor.moveToFirst();

        cursor.close();
        db.close();
        return hasAppointment;
    }

    public void addNotification(String providerEmail, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        String timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        ContentValues values = new ContentValues();
        values.put("provider_email", providerEmail);
        values.put("message", message);
        values.put("timestamp", timestamp);

        db.insert("notifications", null, values);
        db.close();
    }

    public List<Notification> getNotifications(String providerEmail) {
        List<Notification> notifications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM notifications WHERE provider_email = ? ORDER BY id DESC",
                new String[]{providerEmail});

        if (cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String message = cursor.getString(cursor.getColumnIndex("message"));
                @SuppressLint("Range") String timestamp = cursor.getString(cursor.getColumnIndex("timestamp"));
                notifications.add(new Notification(message, timestamp));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notifications;
    }
    public List<Appointment> getAppointmentsReservedBySeeker(String seekerEmail) {
        List<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT a.service_type, a.date, a.time, a.provider_email, a.provider_name, a.city, a.price " +
                "FROM appointments a " +
                "JOIN reserved_appointments r ON " +
                "a.service_type = r.service_type AND a.date = r.date AND a.provider_email = r.provider_email " +
                "WHERE r.seeker_email = ?";

        Cursor cursor = db.rawQuery(query, new String[]{seekerEmail});
        if (cursor.moveToFirst()) {
            do {
                Appointment ap = new Appointment(
                        cursor.getString(0), // service_type
                        cursor.getString(1), // date
                        cursor.getString(2), // time
                        cursor.getString(3)  // provider_email
                );
                ap.setProviderName(cursor.getString(4));
                ap.setCity(cursor.getString(5));
                ap.setPrice(cursor.getString(6));

                list.add(ap);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }








}
