package org.example.context.order;

import org.example.POJOs.order.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderContext {
    private static final ThreadLocal<List<Order>> currentOrders = new ThreadLocal<>();

    public static void setOrders(List<Order> orders) {
        currentOrders.set(orders);
    }

    public static List<Order> getOrders() {
        if (currentOrders.get() == null) {
            currentOrders.set(new ArrayList<>());
        }
        return currentOrders.get();
    }

    public static Order createOrder() {
        Order order = new Order();
        getOrders().add(order);
        return order;
    }

    public static void clear() {
        currentOrders.remove();
    }
}