package foodchainproject;

import java.util.PriorityQueue;

/**
 * DSA: Max-Heap PriorityQueue — higher priority value = served first.
 * VIP orders get priority 10; normal orders get 1–5.
 */
public class PriorityOrderManager {

    // Comparator: higher priority number comes first (max-heap)
    PriorityQueue<Order> priorityQueue =
            new PriorityQueue<>((a, b) -> b.priority - a.priority);

    public void addPriorityOrder(Order order) {
        priorityQueue.offer(order);
    }

    public Order processPriorityOrder() {
        return priorityQueue.poll();
    }

    /** Peek at highest-priority order without removing it. */
    public Order peek() {
        return priorityQueue.peek();
    }

    public int size() {
        return priorityQueue.size();
    }

    public boolean isEmpty() {
        return priorityQueue.isEmpty();
    }

    public void displayPriorityOrders() {
        for (Order o : priorityQueue)
            System.out.println(o);
    }
}
