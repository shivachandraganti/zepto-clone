package com.example.zepto;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

// The class name now matches the file name.
public class Apparel extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apparel);

        recyclerView = findViewById(R.id.recyclerView);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        categoryList = new ArrayList<>();
        // Note: You need to have these drawables in your res/drawable folder.
        // If not, the app will crash. For now, this logic is here.
        categoryList.add(new Category("Men's Topwear", R.drawable.men_top));
        categoryList.add(new Category("Men's Bottomwear", R.drawable.mens_bottom));
        categoryList.add(new Category("Women's Topwear", R.drawable.women_top));
        categoryList.add(new Category("Women's Bottomwear", R.drawable.women_bottom));
        categoryList.add(new Category("Footwear", R.drawable.footwear));
        categoryList.add(new Category("Bags", R.drawable.bags));
        // categoryList.add(new Category("Jewellery", R.drawable.jewellery)); // Assuming this drawable might be missing
        // categoryList.add(new Category("Travel", R.drawable.travel)); // Assuming this drawable might be missing

        categoryAdapter = new CategoryAdapter(this, categoryList);
        recyclerView.setAdapter(categoryAdapter);

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_apparel);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_back) {
                finish(); // Go back to the previous screen
                return true;
            } else if (itemId == R.id.nav_zepto) {
                startActivity(new Intent(getApplicationContext(), ProductPage.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(getApplicationContext(), CategoryActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_apparel) {
                // Already on this screen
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
