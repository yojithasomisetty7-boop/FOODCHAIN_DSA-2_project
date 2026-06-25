package foodchainproject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;

/**
 * Scrollable, colour-coded order table.
 * Columns: # | Order ID | Customer | Phone | Food Item | Category | Price | Status | Priority | VIP
 */
public class OrderTablePanel extends JPanel {

    private final JTable            table;
    private final DefaultTableModel model;

    // Palette
    private static final Color BG_BASE    = new Color(30,  30,  46);
    private static final Color BG_ODD     = new Color(49,  50,  68);
    private static final Color BG_EVEN    = new Color(42,  43,  60);
    private static final Color FG_TEXT    = new Color(205, 214, 244);
    private static final Color FG_HEADER  = new Color(137, 180, 250);
    private static final Color VIP_COLOR  = new Color(250, 179, 135);

    public OrderTablePanel() {
        setLayout(new BorderLayout());
        setBackground(BG_BASE);

        String[] cols = {"#", "Order ID", "Customer", "Phone",
                         "Food Item", "Category", "Price", "Status", "Priority", "VIP"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setBackground(BG_ODD);
        table.setForeground(FG_TEXT);
        table.setGridColor(new Color(69, 71, 90));
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(69, 71, 90));
        table.setSelectionForeground(FG_TEXT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoCreateRowSorter(true);   // click headers to sort

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(24, 24, 37));
        header.setForeground(FG_HEADER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        int[] widths = {30, 65, 130, 105, 150, 75, 70, 125, 65, 40};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Custom renderer — colour per status, highlight VIP rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setOpaque(true);

                boolean isVip = "★".equals(t.getValueAt(row, 9));
                Color base = (row % 2 == 0) ? BG_EVEN : BG_ODD;

                if (sel) {
                    setBackground(new Color(69, 71, 90));
                    setForeground(FG_TEXT);
                } else {
                    setBackground(base);
                    if (col == 7) {                         // Status column
                        setForeground(statusColor(val == null ? "" : val.toString()));
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if (col == 9) {                  // VIP star
                        setForeground(VIP_COLOR);
                        setFont(new Font("Segoe UI", Font.BOLD, 14));
                    } else if (isVip) {
                        setForeground(VIP_COLOR);
                    } else {
                        setForeground(FG_TEXT);
                    }
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                boolean centerCol = (col == 0 || col == 1 || col == 6
                                  || col == 8 || col == 9);
                setHorizontalAlignment(centerCol ? CENTER : LEFT);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_BASE);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
    }

    // ── public API ────────────────────────────────────────────────

    public void addOrder(Order order) {
        int row = model.getRowCount() + 1;
        model.addRow(new Object[]{
            row,
            order.orderId,
            order.customerName,
            order.customerPhone,
            order.foodItem,
            order.category,
            String.format("Rs.%.0f", order.price),
            order.status,
            order.priority,
            order.vip ? "★" : ""
        });
    }

    public void updateOrderStatus(int orderId, String newStatus) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Integer.parseInt(model.getValueAt(i, 1).toString()) == orderId) {
                model.setValueAt(newStatus, i, 7);
                return;
            }
        }
    }

    public void removeOrder(int orderId) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Integer.parseInt(model.getValueAt(i, 1).toString()) == orderId) {
                model.removeRow(i);
                // Re-number the # column
                for (int j = i; j < model.getRowCount(); j++)
                    model.setValueAt(j + 1, j, 0);
                return;
            }
        }
    }

    /** Filter visible rows by a search string (name / food / status). */
    public void applyFilter(String query) {
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        if (query == null || query.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query, 2, 4, 5, 7));
        }
    }

    public JTable getTable()            { return table; }
    public DefaultTableModel getModel() { return model; }

    // ── helpers ───────────────────────────────────────────────────
    private static Color statusColor(String s) {
        return switch (s) {
            case "Received"          -> new Color(137, 180, 250);
            case "Cooking Started"   -> new Color(249, 226, 175);
            case "Quality Check"     -> new Color(250, 179, 135);
            case "Packed"            -> new Color(148, 226, 213);
            case "Out for Delivery"  -> new Color(203, 166, 247);
            case "Delivered"         -> new Color(166, 227, 161);
            case "Cancelled"         -> new Color(243, 139, 168);
            default                  -> new Color(205, 214, 244);
        };
    }
}
