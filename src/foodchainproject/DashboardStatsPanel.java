package foodchainproject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Bottom stats bar — five live metric cards.
 * Cards: Total Orders | VIP Orders | Active | Delivered | Revenue
 */
public class DashboardStatsPanel extends JPanel {

    private final StatCard totalCard;
    private final StatCard vipCard;
    private final StatCard activeCard;
    private final StatCard deliveredCard;
    private final StatCard revenueCard;

    public DashboardStatsPanel() {
        setLayout(new GridLayout(1, 5, 10, 0));
        setBackground(new Color(30, 30, 46));
        setBorder(new EmptyBorder(10, 15, 10, 15));

        totalCard     = new StatCard("Total Orders",  "0",   new Color(137, 180, 250));
        vipCard       = new StatCard("VIP Orders",    "0",   new Color(250, 179, 135));
        activeCard    = new StatCard("Active Orders", "0",   new Color(166, 227, 161));
        deliveredCard = new StatCard("Delivered",     "0",   new Color(203, 166, 247));
        revenueCard   = new StatCard("Revenue",       "Rs.0",new Color(148, 226, 213));

        add(totalCard);
        add(vipCard);
        add(activeCard);
        add(deliveredCard);
        add(revenueCard);
    }

    /** Full update including revenue. */
    public void updateStats(int total, int vip, int active, int delivered, double revenue) {
        totalCard    .setValue(String.valueOf(total));
        vipCard      .setValue(String.valueOf(vip));
        activeCard   .setValue(String.valueOf(active));
        deliveredCard.setValue(String.valueOf(delivered));
        revenueCard  .setValue("Rs." + String.format("%,.0f", revenue));
    }

    /** Backward-compat overload (no revenue). */
    public void updateStats(int total, int vip, int active, int delivered) {
        updateStats(total, vip, active, delivered, 0);
    }

    /** Backward-compat overload (no delivered, no revenue). */
    public void updateStats(int total, int vip, int active) {
        updateStats(total, vip, active, 0, 0);
    }

    // ── inner card ────────────────────────────────────────────────
    static class StatCard extends JPanel {
        private final JLabel valueLabel;

        StatCard(String title, String value, Color accent) {
            setLayout(new BorderLayout(0, 4));
            setBackground(new Color(49, 50, 68));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accent, 2, true),
                    new EmptyBorder(10, 14, 10, 14)));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            titleLabel.setForeground(new Color(166, 173, 200));

            valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
            valueLabel.setForeground(accent);

            add(titleLabel,  BorderLayout.NORTH);
            add(valueLabel,  BorderLayout.CENTER);
        }

        void setValue(String v) { valueLabel.setText(v); }
    }
}
