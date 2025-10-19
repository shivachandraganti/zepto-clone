package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private TextView tvTotalPrice;
    private Button btnCheckout;
    private TextView tvEmptyCartMessage;

    private AppDatabase db;
    private List<CartItem> currentCartItems = new ArrayList<>();
    private double currentTotal = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = AppDatabase.getDatabase(this);

        recyclerView = findViewById(R.id.cartRecyclerView);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnCheckout = findViewById(R.id.btnCheckout);
        tvEmptyCartMessage = findViewById(R.id.tvEmptyCartMessage);

        setupRecyclerView();

        // --- THIS IS THE CORRECTED LOGIC FOR THE CHECKOUT BUTTON ---
        btnCheckout.setOnClickListener(v -> {
            if (currentCartItems != null && !currentCartItems.isEmpty()) {
                // The ONLY job of this button is to navigate to the PaymentActivity.
                // It passes the total amount so the payment screen can display it.
                Intent intent = new Intent(CartActivity.this, PaymentActivity.class);
                intent.putExtra("TOTAL_AMOUNT_TO_PAY", currentTotal);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(new ArrayList<>());
        recyclerView.setAdapter(cartAdapter);
    }

    private void loadCartItems() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            currentCartItems = db.cartDao().getAllCartItems();
            handler.post(() -> updateUI(currentCartItems));
        });
    }

    private void updateUI(List<CartItem> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            // This correctly handles Task #5
            tvEmptyCartMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            btnCheckout.setEnabled(false);
            btnCheckout.setAlpha(0.5f);
            tvTotalPrice.setText("Total: ₹0.00");
        } else {
            tvEmptyCartMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            btnCheckout.setEnabled(true);
            btnCheckout.setAlpha(1.0f);
            cartAdapter.setCartItems(cartItems);
            updateTotalPrice(cartItems);
        }
    }

    private void updateTotalPrice(List<CartItem> cartItems) {
        currentTotal = 0.0;
        for (CartItem item : cartItems) {
            currentTotal += item.getProductPrice() * item.getQuantity();
        }
        tvTotalPrice.setText(String.format(Locale.getDefault(), "Total: ₹%.2f", currentTotal));
    }
}
