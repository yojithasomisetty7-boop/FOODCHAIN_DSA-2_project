package foodchainproject;

/**
 * Calculates a food freshness score (0 – 100).
 *
 * Formula:
 *   score = 100 - (prepTime * 0.5) - (deliveryTime * 0.7) + packagingScore
 * Clamped to [0, 100].
 */
public class FreshnessCalculator {

    public static double calculateFreshness(int prepTime,
                                            int deliveryTime,
                                            int packagingScore) {
        double score = 100
                - (prepTime      * 0.5)
                - (deliveryTime  * 0.7)
                +  packagingScore;
        return Math.max(0, Math.min(100, score));
    }

    /** Human-readable label for a freshness score. */
    public static String getLabel(double score) {
        if (score >= 85) return "Excellent 🟢";
        if (score >= 65) return "Good \uD83D\uDFE1";       // 🟡
        if (score >= 40) return "Fair \uD83D\uDFE0";        // 🟠
        return "Poor \uD83D\uDD34";                         // 🔴
    }
}
