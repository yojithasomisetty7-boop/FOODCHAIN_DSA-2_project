package foodchainproject;

/**
 * DSA: Scoring model for predicting delivery delay.
 *
 * score = trafficLevel + weatherLevel + kitchenLoad  (each 1–10)
 *   <= 10  → LOW      — on time
 *   <= 16  → MEDIUM   — ~10 min delay
 *   <= 22  → HIGH     — ~25 min delay
 *    > 22  → CRITICAL — 45+ min delay
 */
public class PredictiveDelaySystem {

    public enum DelayRisk { LOW, MEDIUM, HIGH, CRITICAL }

    public static class DelayResult {
        public final DelayRisk risk;
        public final int       extraMinutes;
        public final String    message;

        DelayResult(DelayRisk risk, int extra, String msg) {
            this.risk = risk;
            this.extraMinutes = extra;
            this.message = msg;
        }
    }

    public static DelayResult predict(int trafficLevel,
                                      int weatherLevel,
                                      int kitchenLoad) {
        int score = trafficLevel + weatherLevel + kitchenLoad;
        if (score <= 10) return new DelayResult(DelayRisk.LOW,       0, "On time — no delays expected.");
        if (score <= 16) return new DelayResult(DelayRisk.MEDIUM,   10, "Slight delay (~10 min extra).");
        if (score <= 22) return new DelayResult(DelayRisk.HIGH,     25, "Significant delay (~25 min extra).");
        return             new DelayResult(DelayRisk.CRITICAL,      45, "Critical delay (~45+ min). Notify customer!");
    }

    /** Legacy void method kept for backward compat. */
    public static void predictDelay(int trafficLevel,
                                    int weatherLevel,
                                    int kitchenLoad) {
        DelayResult r = predict(trafficLevel, weatherLevel, kitchenLoad);
        System.out.println(r.risk + " — " + r.message);
    }
}
