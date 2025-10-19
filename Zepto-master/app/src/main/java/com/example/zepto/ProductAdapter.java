package com.example.zepto;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;
    private AppDatabase db;

    public ProductAdapter(List<Product> productList, Context context) {
        this.productList = productList;
        this.context = context;
        this.db = AppDatabase.getDatabase(context.getApplicationContext());
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_item, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.productName.setText(product.getName());
        holder.productPrice.setText(String.format(Locale.getDefault(), "₹%.0f", product.getPrice()));
        holder.productMrp.setText(product.getMrp());
        holder.productImage.setImageResource(product.getImageResId());
        holder.productQuantity.setText(product.getQuantity());

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            CartItem itemInCart = db.cartDao().getCartItemByProductId(product.getId());
            handler.post(() -> updateQuantityUI(holder, itemInCart));
        });

        holder.addToCartButton.setOnClickListener(v -> handleAddToCart(holder, product));
        holder.btnIncrease.setOnClickListener(v -> handleIncreaseQuantity(holder, product));
        holder.btnDecrease.setOnClickListener(v -> handleDecreaseQuantity(holder, product));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, SingleProductActivity.class);
            intent.putExtra("product_object", product);
            context.startActivity(intent);
        });
    }

    private void updateQuantityUI(ProductViewHolder holder, CartItem item) {
        if (item == null || item.getQuantity() == 0) {
            holder.addToCartButton.setVisibility(View.VISIBLE);
            holder.quantityControlsContainer.setVisibility(View.GONE);
        } else {
            holder.addToCartButton.setVisibility(View.GONE);
            holder.quantityControlsContainer.setVisibility(View.VISIBLE);
            holder.itemCount.setText(String.valueOf(item.getQuantity()));
        }
    }

    private void handleAddToCart(ProductViewHolder holder, Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CartItem newItem = new CartItem(product, 1);
            db.cartDao().insert(newItem);
            new Handler(Looper.getMainLooper()).post(() -> updateQuantityUI(holder, newItem));
        });
    }

    private void handleIncreaseQuantity(ProductViewHolder holder, Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CartItem item = db.cartDao().getCartItemByProductId(product.getId());
            if (item != null) {
                item.increaseQuantity();
                db.cartDao().update(item);
                new Handler(Looper.getMainLooper()).post(() -> updateQuantityUI(holder, item));
            }
        });
    }

    private void handleDecreaseQuantity(ProductViewHolder holder, Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CartItem item = db.cartDao().getCartItemByProductId(product.getId());
            if (item != null) {
                int newQuantity = item.getQuantity() - 1;
                if (newQuantity > 0) {
                    item.setQuantity(newQuantity);
                    db.cartDao().update(item);
                    new Handler(Looper.getMainLooper()).post(() -> updateQuantityUI(holder, item));
                } else {
                    db.cartDao().deleteCartItem(item);
                    new Handler(Looper.getMainLooper()).post(() -> updateQuantityUI(holder, null));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void setProducts(List<Product> newProducts) {
        this.productList.clear();
        this.productList.addAll(newProducts);
        notifyDataSetChanged();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice, productMrp, productQuantity, itemCount;
        Button addToCartButton, btnIncrease, btnDecrease;
        LinearLayout quantityControlsContainer;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productPrice = itemView.findViewById(R.id.product_price);
            productMrp = itemView.findViewById(R.id.product_mrp);
            productQuantity = itemView.findViewById(R.id.quantity);
            addToCartButton = itemView.findViewById(R.id.add_to_cart);
            quantityControlsContainer = itemView.findViewById(R.id.quantity_controls_container);
            btnIncrease = itemView.findViewById(R.id.btn_increase);
            btnDecrease = itemView.findViewById(R.id.btn_decrease);
            itemCount = itemView.findViewById(R.id.item_count);
        }
    }
}
