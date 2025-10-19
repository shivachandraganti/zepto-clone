package com.example.zepto;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

// This defines the "addresses" table for the database.
@Entity(tableName = "addresses")
public class Address implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String fullName;
    private String streetAddress;
    private String city;
    private String state;
    private String zipCode;

    // Room requires an empty constructor.
    public Address() {}

    // --- Getters and Setters for all fields ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
}
