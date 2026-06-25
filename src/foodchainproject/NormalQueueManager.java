package foodchainproject;

import java.util.LinkedList;
import java.util.Queue;

/**
 * DSA: Queue (FIFO) — normal (non-VIP) orders served in arrival order.
 */
public class NormalQueueManager {

    Queue<Order> normalQueue = new LinkedList<>();

    public void addOrder(Order order) {
        normalQueue.offer(order);
    }

    public Order processOrder() {
        return normalQueue.poll();
    }

    /** Peek at the next order without removing it. */
    public Order peek() {
        return normalQueue.peek();
    }

    public int size() {
        return normalQueue.size();
    }

    public boolean isEmpty() {
        return normalQueue.isEmpty();
    }

    public void displayQueue() {
        for (Order o : normalQueue)
            System.out.println(o);
    }
}
