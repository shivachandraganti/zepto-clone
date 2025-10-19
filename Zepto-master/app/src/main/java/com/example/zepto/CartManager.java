package com.example.zepto;

import java.util.ArrayList;
import java.util.List;

/**
 * DEPRECATED: This class manages the cart in memory and is no longer the primary
 * source of truth. The Room database (CartDao) is now used. This class
 * might still be used in parts of the app that have not been fully migrated.
 */
public class CartManager {
    private static CartManager instance;
    private List<Product> cartItems;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addToCart(Product product) {
        // This should ideally interact with the database now,
        // but for now, we'll keep the in-memory logic.
        cartItems.add(product);
    }

    public void removeFromCart(Product product) {
        cartItems.remove(product);
    }

    public List<Product> getCartItems() {
        // Returns a copy of the list to prevent direct modification.
        return new ArrayList<>(cartItems);
    }



    public void clearCart() {
        cartItems.clear();
    }

    // --- THIS IS THE CORRECTED METHOD ---
    /**
     * Calculates the total price of all items in the cart.
     * @return The total price as a double.
     */
    public double getTotalPrice() {
        double total = 0.0;
        for (Product product : cartItems) {
            // Directly use the double value from getPrice().
            // No need for String parsing or replacing symbols here.
            total += product.getPrice();
        }
        return total;
    }

    public boolean isCartEmpty() {
        return cartItems.isEmpty();
    }
}
