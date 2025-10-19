package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SingleProductActivity extends AppCompatActivity {

    // UI elements from your XML
    private ImageView productImage;
    private TextView productName, productPrice, productMrp, productQuantity, productDescription;
    private Button btnAddToCart;

    // Database instance
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_product);

        // Get the database instance
        db = AppDatabase.getDatabase(this);

        // Initialize all views using the EXACT IDs from your XML file
        productImage = findViewById(R.id.productImage);
        productName = findViewById(R.id.productName);
        productPrice = findViewById(R.id.productPrice);
        productMrp = findViewById(R.id.productMrp);
        productQuantity = findViewById(R.id.productQuantity);
        productDescription = findViewById(R.id.productDescription);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        // Get the Product object passed from the adapter
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("product_object")) {
            Product selectedProduct = (Product) intent.getSerializableExtra("product_object");

            if (selectedProduct != null) {
                // Populate the UI with the product's details
                populateUI(selectedProduct);
                // Set up the click listener for the "Add to Cart" button
                setupAddToCartButton(selectedProduct);
            }
        }
    }

    private void populateUI(Product product) {
        productName.setText(product.getName());
        productImage.setImageResource(product.getImageResId());
        productPrice.setText(String.format(Locale.getDefault(), "₹%.2f", product.getPrice()));
        productMrp.setText(product.getMrp());
        productQuantity.setText("Quantity: " + product.getQuantity());
        productDescription.setText(product.getDescription());
    }

    private void setupAddToCartButton(final Product product) {
        btnAddToCart.setOnClickListener(v -> {
            // Call our method to handle the database operation on a background thread
            addItemToCart(product);
            // Show a confirmation message to the user
            Toast.makeText(this, product.getName() + " added to cart!", Toast.LENGTH_SHORT).show();
        });
    }

    private void addItemToCart(final Product product) {
        // Create a new background thread to perform the database operation
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Check if the item already exists in the cart database
            CartItem existingItem = db.cartDao().getCartItemByProductId(product.getId());

            if (existingItem != null) {
                // If it exists, just increase its quantity and update the record
                existingItem.increaseQuantity();
                db.cartDao().update(existingItem);
            } else {
                // If it's a new item, create a new CartItem record and insert it
                CartItem newItem = new CartItem(product, 1); // Start with quantity 1
                db.cartDao().insert(newItem);
            }
        });
    }
}
