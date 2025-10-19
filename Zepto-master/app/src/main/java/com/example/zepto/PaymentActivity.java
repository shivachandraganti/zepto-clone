package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaymentActivity extends AppCompatActivity {

    private TextView totalAmountTextView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        db = AppDatabase.getDatabase(this);
        totalAmountTextView = findViewById(R.id.total_amount_textview);

        // Get the total amount passed from CartActivity and display it
        double amountToPay = getIntent().getDoubleExtra("TOTAL_AMOUNT_TO_PAY", 0.0);
        totalAmountTextView.setText(String.format(Locale.getDefault(), "To Pay : ₹%.2f", amountToPay));
    }

    // These public methods are called by the android:onClick attributes in your XML
    public void payWithGpay(View view) {
        processPaymentAndCreateOrder("Google Pay");
    }

    public void payWithPhonepe(View view) {
        processPaymentAndCreateOrder("PhonePe");
    }

    public void payWithPaytm(View view) {
        processPaymentAndCreateOrder("Paytm");
    }

    /**
     * This is the new, correct logic. It runs AFTER a payment method is clicked.
     * @param paymentMethod The name of the payment method clicked.
     */
    private void processPaymentAndCreateOrder(String paymentMethod) {
        Toast.makeText(this, "Processing payment via " + paymentMethod, Toast.LENGTH_SHORT).show();

        // Run the entire database transaction on a background thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // 1. Get all items from the cart
            List<CartItem> cartItems = db.cartDao().getAllCartItems();

            // Safeguard in case the user navigates here with an empty cart somehow
            if (cartItems == null || cartItems.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(PaymentActivity.this, "Your cart is empty!", Toast.LENGTH_SHORT).show());
                return;
            }

            // 2. Convert each CartItem into an Order object and save it to the database
            String currentDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
            for (CartItem cartItem : cartItems) {
                Product tempProduct = new Product();
                tempProduct.setId(cartItem.getProductId());
                tempProduct.setName(cartItem.getProductName());
                tempProduct.setPrice(cartItem.getProductPrice());
                tempProduct.setImageResId(cartItem.getProductImageResId());

                // Create and insert the order
                Order order = new Order(tempProduct, currentDate, "Processing");
                db.orderDao().insertOrder(order);
            }

            // 3. Clear the cart database now that the order is placed
            db.cartDao().clearCart();

            // 4. On the main thread, show the confirmation and navigate to the Orders page
            runOnUiThread(() -> {
                Toast.makeText(PaymentActivity.this, "Order Confirmed!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(PaymentActivity.this, OrdersActivity.class);
                // These flags clear the back stack so the user can't go back to the cart or payment screens
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); // Close the payment activity
            });
        });
    }
}
