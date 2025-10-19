package com.example.zepto;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductPage extends AppCompatActivity {

    private View profileIcon;
    private EditText searchBar; // This is our search bar
    private RecyclerView productRecyclerView;
    private BottomNavigationView bottomNavigationView;
    private ProductAdapter productAdapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_page);

        db = AppDatabase.getDatabase(this);

        profileIcon = findViewById(R.id.profile);
        searchBar = findViewById(R.id.search_bar); // Find the search bar
        productRecyclerView = findViewById(R.id.recyclerview);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        setupRecyclerView();
        loadProductsFromDb(); // Load all products initially
        setupNavigation();
        setupSearch(); // --- CALL THE NEW METHOD TO SET UP THE SEARCH BAR ---
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (productAdapter != null) {
            productAdapter.notifyDataSetChanged();
        }
    }

    private void setupRecyclerView() {
        productRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(new ArrayList<>(), this);
        productRecyclerView.setAdapter(productAdapter);
    }

    private void loadProductsFromDb() {
        // This method still loads all products when the page first opens
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            List<Product> products = db.productDao().getAllProducts();
            handler.post(() -> {
                if (products != null) {
                    productAdapter.setProducts(products);
                }
            });
        });
    }

    /**
     * --- THIS IS THE NEW METHOD THAT IMPLEMENTS THE SEARCH LOGIC ---
     */
    private void setupSearch() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed for our use case
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // This is called every time the user types a letter
                String query = s.toString();
                performSearch(query);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed for our use case
            }
        });
    }

    /**
     * --- THIS IS A NEW HELPER METHOD FOR SEARCHING ---
     * It runs a database query on a background thread based on the user's input.
     * @param query The text to search for.
     */
    private void performSearch(String query) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            List<Product> searchResults;
            if (query == null || query.trim().isEmpty()) {
                // If the search bar is empty, show all products
                searchResults = db.productDao().getAllProducts();
            } else {
                // If there is text, use our new search method
                searchResults = db.productDao().searchProductsByName(query);
            }

            // Update the UI with the search results
            handler.post(() -> {
                productAdapter.setProducts(searchResults);
            });
        });
    }

    private void setupNavigation() {
        profileIcon.setOnClickListener(v -> {
            startActivity(new Intent(ProductPage.this, SettingsActivity.class));
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_zepto);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_back) {
                finish();
                return true;
            } else if (itemId == R.id.nav_zepto) {
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(getApplicationContext(), CategoryActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_apparel) {
                startActivity(new Intent(getApplicationContext(), Apparel.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
