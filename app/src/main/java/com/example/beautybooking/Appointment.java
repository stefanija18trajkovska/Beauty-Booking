package com.example.beautybooking;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Appointment {
    private String serviceType;
    private String date;
    private String time;
    private String providerEmail;
    private String providerName;
    private String city;
    private String price;

    private List<String> timeSlots;
    private boolean isReserved = false;

    private Set<String> reservedTimes = new HashSet<>();

    public Appointment(String serviceType, String date, String time, String providerEmail) {
        this.serviceType = serviceType;
        this.date = date;
        this.time = time;
        this.providerEmail = providerEmail;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void addReservedTime(String time) {
        if (time != null) reservedTimes.add(time);
    }

    public boolean isTimeReserved(String t) {
        return t != null && reservedTimes.contains(t);
    }

    public Set<String> getReservedTimes() {
        return reservedTimes;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getProviderEmail() {
        return providerEmail;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public List<String> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<String> timeSlots) {
        this.timeSlots = timeSlots;
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void setReserved(boolean reserved) {
        isReserved = reserved;
    }
}
