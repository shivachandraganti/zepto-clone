package com.example.zepto;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

// Add 'implements Serializable' to the class definition
@Entity(tableName = "orders")
public class Order implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    // --- Product Details Stored in the Order ---
    private String productName;
    private double productPrice;
    private int productImageResId;
    private int originalProductId;

    // --- Order Details ---
    private String date;
    private String status;

    // --- Constructors ---
    public Order() { // Room needs an empty constructor
    }

    // Constructor to build an order from a product
    public Order(Product product, String date, String status) {
        this.originalProductId = product.getId();
        this.productName = product.getName();
        this.productPrice = product.getPrice();
        this.productImageResId = product.getImageResId();
        this.date = date;
        this.status = status;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getProductPrice() { return productPrice; }
    public void setProductPrice(double productPrice) { this.productPrice = productPrice; }

    public int getProductImageResId() { return productImageResId; }
    public void setProductImageResId(int productImageResId) { this.productImageResId = productImageResId; }

    public int getOriginalProductId() { return originalProductId; }
    public void setOriginalProductId(int originalProductId) { this.originalProductId = originalProductId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
