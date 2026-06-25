package foodchainproject;

import java.util.HashMap;

/**
 * DSA: HashMap — O(1) order-status lookup and update.
 */
public class OrderHashMap {

    HashMap<Integer, String> orderMap = new HashMap<>();

    public void updateStatus(int id, String status) {
        orderMap.put(id, status);
    }

    /** Returns the status string, or "Not Found" if ID is unknown. */
    public String getStatusValue(int id) {
        return orderMap.getOrDefault(id, "Not Found");
    }

    public boolean exists(int id) {
        return orderMap.containsKey(id);
    }

    public void removeOrder(int id) {
        orderMap.remove(id);
    }

    /** Legacy void method kept for backward compat (prints to console). */
    public void getStatus(int id) {
        System.out.println(orderMap.containsKey(id)
                ? "Status: " + orderMap.get(id)
                : "Order Not Found");
    }
}
