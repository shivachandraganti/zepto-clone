package com.example.zepto;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {

    private final List<Order> orderList;
    private final Context context;

    public OrdersAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvProductName.setText(order.getProductName());
        holder.tvOrderStatus.setText(String.format("Status: %s", order.getStatus()));
        holder.tvOrderDate.setText(String.format("Ordered on: %s", order.getDate()));
        holder.tvOrderPrice.setText(String.format(Locale.getDefault(), "₹%.2f", order.getProductPrice()));

        if (order.getProductImageResId() != 0) {
            holder.imgProduct.setImageResource(order.getProductImageResId());
        }

        // --- UPDATED CLICK LISTENER ---
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, OrderDetailsActivity.class);
            // Pass the entire Order object in one go.
            intent.putExtra("order_object", order);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // Helper method to update data from the database
    public void setOrders(List<Order> newOrders) {
        this.orderList.clear();
        this.orderList.addAll(newOrders);
        notifyDataSetChanged();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName, tvOrderStatus, tvOrderDate, tvOrderPrice;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs must match your 'order_item.xml'
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderPrice = itemView.findViewById(R.id.tvOrderPrice);
        }
    }
}
