package com.example.zepto;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * =====================================================================
 * IMPORTANT: THIS ENTIRE FILE IS NOW OBSOLETE (DEPRECATED).
 * The application has been migrated to use the Room Database (AppDatabase, OrderDao).
 * This file is no longer used by any of the corrected Activities.
 * The errors are being fixed by commenting out the broken code to allow the project to build.
 * This file can be safely deleted from the project.
 * =====================================================================
 */
public class OrderManager {

    private static final String PREF_NAME = "OrdersPref";
    private static final String KEY_ORDERS = "orders_list";

    // This method is no longer used. Data is fetched from OrderDao.
    public static ArrayList<Order> getOrders(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString(KEY_ORDERS, null);

        if (json == null) return new ArrayList<>();

        Type type = new TypeToken<ArrayList<Order>>() {}.getType();
        return gson.fromJson(json, type);
    }

    /*
    // THIS METHOD IS BROKEN and NO LONGER USED.
    // Order placement is now handled in CartActivity using Room.
    public static void saveNewOrder(Context context, ArrayList<Product> cartItems) {
        // The constructor new Order(id, date, status, products) no longer exists.
    }
    */

    /*
    // THIS METHOD IS BROKEN and NO LONGER USED.
    // Order status updates are now handled in OrderDetailsActivity using OrderDao.
    public static void updateOrderStatus(Context context, int orderId, String newStatus) {
        ArrayList<Order> orders = getOrders(context);
        for (Order order : orders) {
            // The method getOrderId() does not exist. It is now getId().
            // The constructor new Order(...) with these parameters does not exist.
            // if (order.getOrderId() == orderId) {
            //     order = new Order(orderId, order.getDate(), newStatus, order.getProducts());
            //     break;
            // }
        }
        saveAllOrders(context, orders);
    }
    */

    // This method is no longer used.
    public static void saveAllOrders(Context context, ArrayList<Order> updatedOrders) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        prefs.edit().putString(KEY_ORDERS, gson.toJson(updatedOrders)).apply();
    }
}
