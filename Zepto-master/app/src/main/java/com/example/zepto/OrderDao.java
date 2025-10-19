package com.example.zepto;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface OrderDao {

    /**
     * Inserts a single new order into the "orders" table.
     */
    @Insert
    void insertOrder(Order order);

    /**
     * Gets all orders from the table, ordering them by ID descending (newest first).
     * @return A list of all Order objects.
     */
    @Query("SELECT * FROM orders ORDER BY id DESC")
    List<Order> getAllOrders();

    /**
     * THIS IS THE MISSING METHOD.
     * It updates the status of a specific order based on its ID.
     * This is required by OrderDetailsActivity to handle cancellations.
     * @param orderId The ID of the order to update.
     * @param newStatus The new status string (e.g., "Canceled").
     */
    @Query("UPDATE orders SET status = :newStatus WHERE id = :orderId")
    void updateOrderStatus(int orderId, String newStatus);
}
