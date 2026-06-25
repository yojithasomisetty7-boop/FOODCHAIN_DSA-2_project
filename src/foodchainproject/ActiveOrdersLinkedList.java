package foodchainproject;

import java.util.LinkedList;

/**
 * DSA: Doubly-LinkedList — stores every active order.
 * Supports add, remove, find-by-id, and size.
 */
public class ActiveOrdersLinkedList {

    LinkedList<Order> activeOrders = new LinkedList<>();

    public void addOrder(Order order) {
        activeOrders.addLast(order);
    }

    public void removeOrder(Order order) {
        activeOrders.remove(order);
    }

    /** Find an order by its ID; returns null if not found. */
    public Order findById(int orderId) {
        for (Order o : activeOrders)
            if (o.orderId == orderId) return o;
        return null;
    }

    public int size() {
        return activeOrders.size();
    }

    public void displayOrders() {
        for (Order o : activeOrders)
            System.out.println(o);
    }
}
