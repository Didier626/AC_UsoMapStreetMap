package com.example.ac_usomapstreetmap;

import java.io.Serializable;

public class MarkerData implements Serializable {
    private String name;
    private double latitude;
    private double longitude;
    private String address;

    public MarkerData() {
    }

    public MarkerData(String name, double latitude, double longitude, String address) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return name != null ? name : String.format("%.6f, %.6f", latitude, longitude);
    }
}

