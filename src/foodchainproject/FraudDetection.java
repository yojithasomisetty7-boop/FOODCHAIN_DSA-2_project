package foodchainproject;

import java.util.HashMap;
import java.util.HashSet;

/**
 * DSA: HashSet for O(1) duplicate-cancellation detection.
 * Enhanced: tracks cancel count per order — 3+ = high-risk flag.
 */
public class FraudDetection {

    // Kept public so DashboardUI can check membership directly
    HashSet<Integer>      cancelledOrders = new HashSet<>();
    HashMap<Integer, Integer> cancelCount = new HashMap<>();

    public enum FraudResult { FIRST_CANCEL, SUSPECTED_FRAUD, HIGH_RISK }

    /**
     * Report a cancellation for an order.
     * Returns the risk level based on repeat cancellations.
     */
    public FraudResult reportCancelledOrder(int orderId) {
        int count = cancelCount.merge(orderId, 1, Integer::sum);
        cancelledOrders.add(orderId);

        if (count >= 3) {
            System.out.println("HIGH RISK FRAUD — Order #" + orderId
                    + " cancelled " + count + " times!");
            return FraudResult.HIGH_RISK;
        }
        if (count == 2) {
            System.out.println("Suspected Fraud — Order #" + orderId
                    + " cancelled twice.");
            return FraudResult.SUSPECTED_FRAUD;
        }
        System.out.println("Cancellation Recorded for Order #" + orderId);
        return FraudResult.FIRST_CANCEL;
    }

    public int getCancelCount(int orderId) {
        return cancelCount.getOrDefault(orderId, 0);
    }
}
