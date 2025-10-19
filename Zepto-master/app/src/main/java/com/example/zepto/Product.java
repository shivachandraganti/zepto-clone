package com.example.zepto;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "products")
public class Product implements Serializable { // Make sure it's Serializable

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private double price;
    private String mrp; // <-- ADD THIS
    private String quantity; // <-- ADD THIS
    private String description;
    private int imageResId;

    // Room needs an empty constructor
    public Product() {}

    // A constructor that matches your app's logic
    public Product(String name, double price, String mrp, String quantity, String description, int imageResId) {
        this.name = name;
        this.price = price;
        this.mrp = mrp;
        this.quantity = quantity;
        this.description = description;
        this.imageResId = imageResId;
    }

    // --- Getters and Setters for all fields (Important!) ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getMrp() { return mrp; } // <-- ADD THIS
    public void setMrp(String mrp) { this.mrp = mrp; } // <-- ADD THIS

    public String getQuantity() { return quantity; } // <-- ADD THIS
    public void setQuantity(String quantity) { this.quantity = quantity; } // <-- ADD THIS

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
}
