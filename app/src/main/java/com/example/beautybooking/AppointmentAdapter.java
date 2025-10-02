package com.example.beautybooking;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private List<Appointment> appointmentList;
    private boolean showTime;
    private String userEmail;
    private Context context;

    public AppointmentAdapter(Context context, List<Appointment> appointmentList, boolean showTime, String userEmail) {
        this.context = context;
        this.appointmentList = appointmentList;
        this.showTime = showTime;
        this.userEmail = userEmail;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);

        holder.serviceTypeText.setText(appointment.getServiceType());
        holder.dateText.setText(appointment.getDate());

        // Студио и град
        holder.providerCityText.setText(
                appointment.getProviderName() + " – " + appointment.getCity() + " 📍"
        );

        if (showTime) {
            List<String> times = appointment.getTimeSlots();
            if (times == null || times.isEmpty()) {
                times = new ArrayList<>();
                String joined = appointment.getTime();
                if (joined != null && !joined.isEmpty()) {
                    for (String t : joined.split(",")) times.add(t.trim());
                }
            }

            if (times == null || times.isEmpty()) {
                holder.timeText.setText("");
            } else {
                SpannableStringBuilder sb = new SpannableStringBuilder();
                for (int i = 0; i < times.size(); i++) {
                    String t = times.get(i);
                    int start = sb.length();
                    sb.append(t);

                    if (!appointment.isTimeReserved(t)) {
                        // слободен → bold
                        sb.setSpan(new StyleSpan(Typeface.BOLD),
                                start, start + t.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    } else {
                        // резервиран → нормален
                        sb.setSpan(new ForegroundColorSpan(Color.parseColor("#BBBBBB")),
                                start, start + t.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }

                    if (i < times.size() - 1) sb.append(", ");
                }
                holder.timeText.setText(sb);
            }
            holder.timeText.setVisibility(View.VISIBLE);
        } else {
            holder.timeText.setVisibility(View.GONE);
        }


        holder.itemView.setOnClickListener(v -> {
            DatabaseHelper db = new DatabaseHelper(context);
            Intent intent = new Intent(context, AppointmentDetailsActivity.class);
            intent.putExtra("service_type", appointment.getServiceType());
            intent.putExtra("date", appointment.getDate());
            intent.putExtra("provider_email", appointment.getProviderEmail());
            intent.putExtra("user_email", userEmail);
            intent.putExtra("price", appointment.getPrice());

            ArrayList<String> timeSlots = db.getTimeSlotsForAppointment(
                    appointment.getServiceType(),
                    appointment.getDate(),
                    appointment.getProviderEmail()
            );
            if (timeSlots == null) timeSlots = new ArrayList<>();
            intent.putExtra("time_slots", timeSlots);

            context.startActivity(intent);
        });


        boolean allTaken = appointment.getTimeSlots() != null
                && !appointment.getTimeSlots().isEmpty()
                && appointment.getReservedTimes() != null
                && appointment.getReservedTimes().size() == appointment.getTimeSlots().size();

        holder.itemView.setBackgroundColor(Color.parseColor(allTaken ? "#2E1B4F" : "#1E1E1E"));
    }



    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    public void updateData(List<Appointment> newData) {
        this.appointmentList = newData;
        notifyDataSetChanged();
    }

    public static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView serviceTypeText, dateText, timeText, providerCityText;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceTypeText = itemView.findViewById(R.id.serviceTypeText);
            dateText = itemView.findViewById(R.id.dateText);
            timeText = itemView.findViewById(R.id.timeText);
            providerCityText = itemView.findViewById(R.id.providerCityText);
        }
    }
}
