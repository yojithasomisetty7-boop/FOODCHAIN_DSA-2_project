package foodchainproject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * DSA: Directed Graph (DAG) — kitchen workflow pipeline.
 *
 * Stages:
 *   Order Received → Cooking Started → Quality Check → Packed
 *   → Out for Delivery → Delivered
 *
 * Includes BFS traversal + an inner Swing panel (KitchenFlowPanel)
 * that visualises the pipeline with the current stage highlighted.
 * Inlined here so no extra file is added to the project.
 */
public class KitchenGraph {

    // LinkedHashMap preserves insertion order
    Map<String, List<String>> graph = new LinkedHashMap<>();

    static final List<String> STAGES = Arrays.asList(
            "Order Received",
            "Cooking Started",
            "Quality Check",
            "Packed",
            "Out for Delivery",
            "Delivered"
    );

    public KitchenGraph() {
        graph.put("Order Received",   Arrays.asList("Cooking Started"));
        graph.put("Cooking Started",  Arrays.asList("Quality Check"));
        graph.put("Quality Check",    Arrays.asList("Packed"));
        graph.put("Packed",           Arrays.asList("Out for Delivery"));
        graph.put("Out for Delivery", Arrays.asList("Delivered"));
        graph.put("Delivered",        Collections.emptyList());
    }

    /** BFS from "Order Received" — returns stages in pipeline order. */
    public List<String> bfsOrder() {
        List<String>  result  = new ArrayList<>();
        Queue<String> queue   = new LinkedList<>();
        Set<String>   visited = new LinkedHashSet<>();
        queue.offer("Order Received");
        while (!queue.isEmpty()) {
            String cur = queue.poll();
            if (visited.contains(cur)) continue;
            visited.add(cur);
            result.add(cur);
            for (String next : graph.getOrDefault(cur, Collections.emptyList()))
                queue.offer(next);
        }
        return result;
    }

    /** Returns the next stage after the current one, or null if at the end. */
    public String nextStage(String current) {
        List<String> next = graph.get(current);
        return (next != null && !next.isEmpty()) ? next.get(0) : null;
    }

    public void displayWorkflow() {
        for (String stage : STAGES) {
            List<String> next = graph.get(stage);
            System.out.println(stage + " → "
                    + (next != null && !next.isEmpty() ? next.get(0) : "(end)"));
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  INNER CLASS — visual pipeline panel (used by DashboardUI)
    // ══════════════════════════════════════════════════════════════
    public static class FlowPanel extends JPanel {

        private final KitchenGraph kg;
        private String highlighted = "Order Received";

        private static final Color C_BASE    = new Color(30,  30,  46);
        private static final Color C_SURFACE = new Color(49,  50,  68);
        private static final Color C_DIM     = new Color(99, 102, 130);
        private static final Color C_ACTIVE  = new Color(166, 227, 161);
        private static final Color C_DONE    = new Color(148, 226, 213);
        private static final Color C_SUB     = new Color(166, 173, 200);

        public FlowPanel(KitchenGraph kg) {
            this.kg = kg;
            setBackground(C_BASE);
            setBorder(new EmptyBorder(30, 20, 30, 20));
        }

        /** Re-highlight the pipeline at the given order status. */
        public void highlight(String orderStatus) {
            highlighted = switch (orderStatus) {
                case "Received"          -> "Order Received";
                case "Cooking Started"   -> "Cooking Started";
                case "Quality Check"     -> "Quality Check";
                case "Packed"            -> "Packed";
                case "Out for Delivery"  -> "Out for Delivery";
                case "Delivered"         -> "Delivered";
                default                  -> orderStatus;
            };
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            List<String> stages = kg.bfsOrder();
            int n = stages.size(), w = getWidth(), h = getHeight();
            int bw = 130, bh = 48, gap = 24;
            int totalW = n * bw + (n - 1) * gap;
            int startX = (w - totalW) / 2;
            int y      = h / 2 - bh / 2;

            // Title
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(new Color(137, 180, 250));
            String title = "Kitchen Workflow Pipeline  (BFS Order)";
            g2.drawString(title, (w - g2.getFontMetrics().stringWidth(title)) / 2, y - 32);

            int activeIdx = stages.indexOf(highlighted);

            for (int i = 0; i < n; i++) {
                String stage = stages.get(i);
                int    bx    = startX + i * (bw + gap);

                boolean isActive = stage.equals(highlighted);
                boolean isDone   = activeIdx >= 0 && i < activeIdx;

                Color boxColor  = isActive ? C_ACTIVE : isDone ? C_DONE : C_SURFACE;
                Color textColor = (isActive || isDone) ? C_BASE : C_DIM;

                // Fill
                g2.setColor(new Color(boxColor.getRed(), boxColor.getGreen(),
                                       boxColor.getBlue(), isActive ? 255 : 170));
                g2.fillRoundRect(bx, y, bw, bh, 14, 14);

                // Border
                g2.setColor(boxColor);
                g2.setStroke(new BasicStroke(isActive ? 3f : 1.5f));
                g2.drawRoundRect(bx, y, bw, bh, 14, 14);

                // Label
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(textColor);
                drawCentred(g2, stage, bx + bw / 2, y + bh / 2);

                // Step number
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(isDone ? C_DONE : C_DIM);
                String step = "Step " + (i + 1);
                g2.drawString(step, bx + bw / 2 - g2.getFontMetrics().stringWidth(step) / 2, y + bh + 16);

                // Arrow
                if (i < n - 1) {
                    int ax = bx + bw + 4, ay = y + bh / 2;
                    g2.setColor(isDone ? C_DONE : C_DIM);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawLine(ax, ay, ax + gap - 8, ay);
                    int[] px = {ax + gap - 8, ax + gap - 16, ax + gap - 16};
                    int[] py = {ay,            ay - 5,         ay + 5};
                    g2.fillPolygon(px, py, 3);
                }
            }

            // Legend
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            drawDot(g2, 20,       h - 20, C_ACTIVE,  "Current stage");
            drawDot(g2, 160,      h - 20, C_DONE,    "Completed");
            drawDot(g2, 280,      h - 20, C_SURFACE, "Pending");
        }

        private void drawCentred(Graphics2D g2, String text, int cx, int cy) {
            FontMetrics fm    = g2.getFontMetrics();
            String[]    words = text.split(" ");
            if (fm.stringWidth(text) <= 118) {
                g2.drawString(text, cx - fm.stringWidth(text) / 2, cy + fm.getAscent() / 2 - 2);
                return;
            }
            int mid = words.length / 2;
            StringBuilder l1 = new StringBuilder(), l2 = new StringBuilder();
            for (int i = 0; i < words.length; i++)
                (i < mid ? l1 : l2).append(words[i]).append(" ");
            String s1 = l1.toString().trim(), s2 = l2.toString().trim();
            g2.drawString(s1, cx - fm.stringWidth(s1) / 2, cy - 1);
            g2.drawString(s2, cx - fm.stringWidth(s2) / 2, cy + fm.getHeight() - 1);
        }

        private void drawDot(Graphics2D g2, int x, int y, Color color, String label) {
            g2.setColor(color);
            g2.fillOval(x, y - 9, 12, 12);
            g2.setColor(new Color(166, 173, 200));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString(label, x + 17, y + 1);
        }
    }
}
