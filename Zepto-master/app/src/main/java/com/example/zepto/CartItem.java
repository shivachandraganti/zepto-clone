package com.example.zepto;import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cart_items")
public class CartItem {

    @PrimaryKey
    private int productId; // The ID of the product in the cart. This is the Primary Key.

    private String productName;
    private double productPrice;
    private int productImageResId;

    private int quantity; // How many of this item are in the cart.

    // --- Constructors, Getters, and Setters ---
    public CartItem() { // Room needs an empty constructor
    }

    // A helpful constructor to create a CartItem from a Product
    public CartItem(Product product, int quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.productPrice = product.getPrice();
        this.productImageResId = product.getImageResId();
        this.quantity = quantity;
    }

    // --- Getters and Setters ---
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getProductPrice() { return productPrice; }
    public void setProductPrice(double productPrice) { this.productPrice = productPrice; }

    public int getProductImageResId() { return productImageResId; }
    public void setProductImageResId(int productImageResId) { this.productImageResId = productImageResId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // Helper method to increase quantity
    public void increaseQuantity() {
        this.quantity++;
    }
}
