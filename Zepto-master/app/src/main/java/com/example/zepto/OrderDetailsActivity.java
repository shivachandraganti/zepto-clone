package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class OrderDetailsActivity extends AppCompatActivity {

    private TextView tvOrderId, tvProductName, tvPrice, tvDescription, tvDate, tvStatus;
    private ImageView imgProduct;
    private Button btnCancel;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        db = AppDatabase.getDatabase(this);

        // Initialize all views from your layout
        tvOrderId = findViewById(R.id.tvOrderId);
        tvProductName = findViewById(R.id.tvProductName);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        imgProduct = findViewById(R.id.imgProduct);
        tvDate = findViewById(R.id.tvDate);
        tvStatus = findViewById(R.id.tvStatus);
        btnCancel = findViewById(R.id.btnCancel);

        // Get the Order object from the Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("order_object")) {
            Order order = (Order) intent.getSerializableExtra("order_object");
            if (order != null) {
                populateUI(order);
                setupCancelButton(order);
            }
        }
    }

    /**
     * Populates the UI fields with data from the Order object.
     * @param order The Order object containing the details to display.
     */
    private void populateUI(Order order) {
        tvOrderId.setText(String.format(Locale.getDefault(), "Order #%d", order.getId()));
        tvProductName.setText(order.getProductName());
        tvPrice.setText(String.format(Locale.getDefault(), "₹%.2f", order.getProductPrice()));
        tvDate.setText(String.format("Ordered on: %s", order.getDate()));
        tvStatus.setText(order.getStatus());

        // We assume tvDescription might not be in the order details layout, so we check for null.
        if (tvDescription != null) {
            // Your 'Order' entity does not have a description field. You could add one,
            // or just hide this TextView if it's not needed for orders.
            // tvDescription.setText(order.getDescription());
        }

        if ("Canceled".equalsIgnoreCase(order.getStatus())) {
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_light));
            btnCancel.setEnabled(false);
            btnCancel.setText("Order Canceled");
        } else {
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            btnCancel.setEnabled(true);
            btnCancel.setText("Cancel Order");
        }

        if (order.getProductImageResId() != 0) {
            imgProduct.setImageResource(order.getProductImageResId());
        }
    }

    /**
     * Sets up the click listener for the cancel button.
     * @param order The order to be canceled.
     */
    private void setupCancelButton(Order order) {
        btnCancel.setOnClickListener(v -> {
            // Run the database update on a background thread
            AppDatabase.databaseWriteExecutor.execute(() -> {
                db.orderDao().updateOrderStatus(order.getId(), "Canceled");

                // Update the UI back on the main thread
                runOnUiThread(() -> {
                    Toast.makeText(this, "Order Canceled", Toast.LENGTH_SHORT).show();
                    // Refresh the UI to instantly show the new "Canceled" status
                    order.setStatus("Canceled");
                    populateUI(order);
                });
            });
        });
    }
}
