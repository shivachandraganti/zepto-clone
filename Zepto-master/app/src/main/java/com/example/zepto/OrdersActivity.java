package com.example.zepto;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrdersAdapter ordersAdapter;
    private TextView tvNoOrdersMessage;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders); // This correctly uses your layout file

        db = AppDatabase.getDatabase(this);

        // --- THIS IS THE FINAL CORRECTION FOR THIS FILE ---
        // Using the correct IDs from your activity_orders.xml file
        recyclerView = findViewById(R.id.orders_list);
        tvNoOrdersMessage = findViewById(R.id.tv_no_orders);

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load orders from the database every time the screen is shown
        loadOrdersFromDatabase();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        ordersAdapter = new OrdersAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(ordersAdapter);
    }

    private void loadOrdersFromDatabase() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            // Background: Get all orders from the database using the DAO
            List<Order> orders = db.orderDao().getAllOrders();

            // Main thread: Update the UI with the fetched list
            handler.post(() -> {
                if (orders == null || orders.isEmpty()) {
                    // If the list is empty, show the "No orders yet" message
                    tvNoOrdersMessage.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    // If there are orders, show the list and hide the message
                    tvNoOrdersMessage.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    // Update the adapter with the fresh data from the database
                    ordersAdapter.setOrders(orders);
                }
            });
        });
    }
}
