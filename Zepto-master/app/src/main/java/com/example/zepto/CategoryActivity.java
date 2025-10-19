package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryActivity extends AppCompatActivity {

    private RecyclerView groceriesRecyclerView;
    private RecyclerView snacksRecyclerView;
    private BottomNavigationView bottomNavigationView;
    private ProductAdapter groceriesAdapter;
    private ProductAdapter snacksAdapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        db = AppDatabase.getDatabase(this.getApplicationContext());

        groceriesRecyclerView = findViewById(R.id.recyclerview);
        snacksRecyclerView = findViewById(R.id.recyclerview1);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        setupRecyclerViews();
        loadProductsFromDb();
        setupBottomNavigation();
    }

    private void setupRecyclerViews() {
        groceriesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        groceriesAdapter = new ProductAdapter(new ArrayList<>(), this);
        groceriesRecyclerView.setAdapter(groceriesAdapter);

        snacksRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        snacksAdapter = new ProductAdapter(new ArrayList<>(), this);
        snacksRecyclerView.setAdapter(snacksAdapter);
    }

    private void loadProductsFromDb() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            List<Product> products = db.productDao().getAllProducts();
            handler.post(() -> {
                if (products != null) {
                    groceriesAdapter.setProducts(products);
                    snacksAdapter.setProducts(products);
                }
            });
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_categories);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_zepto) {
                startActivity(new Intent(CategoryActivity.this, ProductPage.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_categories) {
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(CategoryActivity.this, CartActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_apparel) {
                // --- THIS IS THE FIX ---
                // Now correctly navigates to your Apparel.class
                startActivity(new Intent(CategoryActivity.this, Apparel.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_back) {
                finish();
                return true;
            }
            return false;
        });
    }
}
