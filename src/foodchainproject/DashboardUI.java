package foodchainproject;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Main application window.
 *
 * Layout:
 *   TOP    — title bar + live clock + Export CSV button
 *   WEST   — sidebar (Orders | DSA Tools | Queues | Kitchen | Utilities)
 *   CENTER — split: left = tabbed (Orders table | Kitchen Flow), right = log
 *   SOUTH  — stats bar (5 cards)
 */
public class DashboardUI extends JFrame {

    // ── Palette ───────────────────────────────────────────────────
    private static final Color C_BASE    = new Color(30,  30,  46);
    private static final Color C_MANTLE  = new Color(24,  24,  37);
    private static final Color C_SURFACE = new Color(49,  50,  68);
    private static final Color C_OVERLAY = new Color(69,  71,  90);
    private static final Color C_TEXT    = new Color(205, 214, 244);
    private static final Color C_SUBTEXT = new Color(166, 173, 200);
    private static final Color C_BLUE    = new Color(137, 180, 250);
    private static final Color C_GREEN   = new Color(166, 227, 161);
    private static final Color C_PEACH   = new Color(250, 179, 135);
    private static final Color C_MAUVE   = new Color(203, 166, 247);
    private static final Color C_RED     = new Color(243, 139, 168);
    private static final Color C_TEAL    = new Color(148, 226, 213);
    private static final Color C_YELLOW  = new Color(249, 226, 175);

    // ── DSA back-ends ─────────────────────────────────────────────
    private final ActiveOrdersLinkedList linkedList   = new ActiveOrdersLinkedList();
    private final PriorityOrderManager   priorityMgr  = new PriorityOrderManager();
    private final NormalQueueManager     normalQueue  = new NormalQueueManager();
    private final FraudDetection         fraudDetect  = new FraudDetection();
    private final OrderHashMap           orderHashMap = new OrderHashMap();
    private final OrderTree              orderTree    = new OrderTree();
    private final KitchenGraph           kitchenGraph = new KitchenGraph();
    private final DeliveryGraph          deliveryGraph;

    // ── UI components ─────────────────────────────────────────────
    private OrderTablePanel     tablePanel;
    private DashboardStatsPanel statsPanel;
    private JTextArea           logArea;
    private JLabel              clockLabel;
    private JTextField          searchField;
    private KitchenGraph.FlowPanel kitchenFlowPanel;

    // ── State ─────────────────────────────────────────────────────
    private int    totalOrders    = 0;
    private int    vipOrders      = 0;
    private int    deliveredCount = 0;
    private double totalRevenue   = 0.0;
    private int    nextOrderId    = 1001;

    // ═════════════════════════════════════════════════════════════
    public DashboardUI() {
        deliveryGraph = buildSampleGraph();

        setTitle("FoodChain — Smart Restaurant & Delivery Logistics");
        setSize(1400, 860);
        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(C_BASE);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildSideBar(),   BorderLayout.WEST);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        startClock();
        refreshStats();
        setVisible(true);
        log("✅  FoodChain system ready. Good " + greeting() + "!");
    }

    // ═════════════════════════════════════════════════════════════
    //  TOP BAR
    // ═════════════════════════════════════════════════════════════
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_MANTLE);
        bar.setBorder(new EmptyBorder(11, 20, 11, 20));

        JLabel logo = new JLabel("🍽️   FoodChain — Smart Restaurant & Delivery Logistics");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        logo.setForeground(C_BLUE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setBackground(C_MANTLE);

        JButton exportBtn = actionBtn("⬇  Export CSV", C_TEAL);
        exportBtn.addActionListener(e -> exportOrdersCSV());

        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clockLabel.setForeground(C_SUBTEXT);

        right.add(exportBtn);
        right.add(clockLabel);
        bar.add(logo,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ═════════════════════════════════════════════════════════════
    //  SIDE BAR
    // ═════════════════════════════════════════════════════════════
    private JPanel buildSideBar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(C_MANTLE);
        side.setBorder(new EmptyBorder(14, 8, 14, 8));
        side.setPreferredSize(new Dimension(210, 0));

        addSection(side, "ORDERS");
        addSideBtn(side, "➕  Add Normal Order",  C_BLUE,    e -> openAddOrderDialog(false));
        addSideBtn(side, "⭐  Add VIP Order",      C_PEACH,   e -> openAddOrderDialog(true));
        addSideBtn(side, "🔄  Update Status",      C_TEAL,    e -> openUpdateStatusDialog());
        addSideBtn(side, "❌  Cancel Order",       C_RED,     e -> openCancelOrderDialog());

        addSection(side, "DSA TOOLS");
        addSideBtn(side, "🌿  Freshness Score",    C_GREEN,   e -> openFreshnessDialog());
        addSideBtn(side, "🕵️  Fraud Check",         C_RED,     e -> openFraudDialog());
        addSideBtn(side, "🗺️  Delivery Route",      C_MAUVE,   e -> openDeliveryGraphDialog());
        addSideBtn(side, "🌳  Order Tree",          C_YELLOW,  e -> openTreeDialog());
        addSideBtn(side, "⏱️  Predict Delay",       C_PEACH,   e -> openDelayDialog());
        addSideBtn(side, "🔍  Order Lookup",        C_TEAL,    e -> openLookupDialog());

        addSection(side, "QUEUES");
        addSideBtn(side, "📋  Process Normal",      C_BLUE,    e -> processNext());
        addSideBtn(side, "🏆  Process VIP",         C_PEACH,   e -> processVipNext());
        addSideBtn(side, "📊  Queue Status",        C_MAUVE,   e -> showQueueStatus());

        addSection(side, "KITCHEN");
        addSideBtn(side, "🍳  Advance Order Stage", C_YELLOW,  e -> openAdvanceStageDialog());

        addSection(side, "UTILITIES");
        addSideBtn(side, "🧹  Clear Log",           C_OVERLAY, e -> logArea.setText(""));

        side.add(Box.createVerticalGlue());
        return side;
    }

    private void addSection(JPanel p, String text) {
        p.add(Box.createVerticalStrut(12));
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(C_OVERLAY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 5, 2, 0));
        p.add(l);
        p.add(Box.createVerticalStrut(3));
    }

    private void addSideBtn(JPanel p, String text, Color accent, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(C_TEXT);
        btn.setBackground(C_SURFACE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                new EmptyBorder(5, 11, 5, 11)));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(C_OVERLAY); }
            public void mouseExited (MouseEvent e) { btn.setBackground(C_SURFACE); }
        });
        btn.addActionListener(al);
        p.add(btn);
        p.add(Box.createVerticalStrut(4));
    }

    // ═════════════════════════════════════════════════════════════
    //  CENTER — tabbed content + log
    // ═════════════════════════════════════════════════════════════
    private JSplitPane buildCenter() {
        // ── Tabs ──────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(C_BASE);
        tabs.setForeground(C_TEXT);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tab 1: Orders table + search
        tabs.addTab("📦  Orders", buildOrdersTab());

        // Tab 2: Kitchen Flow visualiser
        kitchenFlowPanel = new KitchenGraph.FlowPanel(kitchenGraph);
        tabs.addTab("🍳  Kitchen Flow", kitchenFlowPanel);

        // Tab 3: DSA info
        tabs.addTab("📐  DSA Info", buildDsaInfoTab());

        // ── Log panel ─────────────────────────────────────────────
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(C_MANTLE);
        logArea.setForeground(C_TEAL);
        logArea.setCaretColor(C_TEXT);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createEmptyBorder());
        logScroll.getViewport().setBackground(C_MANTLE);

        JLabel logTitle = new JLabel("  📜  System Log");
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logTitle.setForeground(C_TEAL);
        logTitle.setOpaque(true);
        logTitle.setBackground(C_MANTLE);
        logTitle.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel logWrapper = new JPanel(new BorderLayout());
        logWrapper.setBackground(C_BASE);
        logWrapper.setBorder(new EmptyBorder(8, 0, 0, 8));
        logWrapper.add(logTitle,   BorderLayout.NORTH);
        logWrapper.add(logScroll,  BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabs, logWrapper);
        split.setDividerLocation(960);
        split.setDividerSize(4);
        split.setBorder(null);
        return split;
    }

    // ── Orders Tab ────────────────────────────────────────────────
    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(C_BASE);
        p.setBorder(new EmptyBorder(8, 8, 4, 4));

        // Search row
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setBackground(C_BASE);
        searchRow.setBorder(new EmptyBorder(0, 0, 8, 0));

        searchField = styledField("");
        searchField.setToolTipText("Search by customer, food item or status");

        JButton searchBtn = actionBtn("🔍  Search", C_BLUE);
        JButton clearBtn  = actionBtn("✕  Clear",   C_OVERLAY);
        searchBtn.addActionListener(e -> tablePanel.applyFilter(searchField.getText().trim()));
        clearBtn .addActionListener(e -> { searchField.setText(""); tablePanel.applyFilter(""); });

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnGroup.setBackground(C_BASE);
        btnGroup.add(searchBtn);
        btnGroup.add(clearBtn);

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(btnGroup,    BorderLayout.EAST);

        tablePanel = new OrderTablePanel();

        JLabel title = new JLabel("  📦  Active Orders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(C_BLUE);
        title.setOpaque(true);
        title.setBackground(C_MANTLE);
        title.setBorder(new EmptyBorder(7, 10, 7, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(C_BASE);
        top.add(title,     BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        p.add(top,        BorderLayout.NORTH);
        p.add(tablePanel, BorderLayout.CENTER);
        return p;
    }

    // ── DSA Info Tab ──────────────────────────────────────────────
    private JPanel buildDsaInfoTab() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBackground(C_MANTLE);
        area.setForeground(C_SUBTEXT);
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        area.setText(
            "DSA STRUCTURES USED IN THIS PROJECT\n"
          + "=====================================\n\n"
          + "1. LinkedList  (ActiveOrdersLinkedList)\n"
          + "   - Stores all active orders\n"
          + "   - O(1) add/remove, O(n) search\n\n"
          + "2. Queue / FIFO  (NormalQueueManager)\n"
          + "   - Normal orders served in arrival order\n"
          + "   - Uses Java LinkedList as Queue\n\n"
          + "3. Max-Heap PriorityQueue  (PriorityOrderManager)\n"
          + "   - VIP orders always served first\n"
          + "   - O(log n) insert/poll\n\n"
          + "4. HashMap  (OrderHashMap)\n"
          + "   - O(1) status lookup by Order ID\n\n"
          + "5. HashSet  (FraudDetection)\n"
          + "   - O(1) duplicate-cancel detection\n\n"
          + "6. Binary Tree  (OrderTree)\n"
          + "   - Categorises orders: Veg/Non-Veg → status\n"
          + "   - Pre-order, In-order, Post-order traversals\n\n"
          + "7. Weighted Graph + Dijkstra  (DeliveryGraph)\n"
          + "   - Finds shortest delivery route\n"
          + "   - O((V+E) log V) using priority queue\n\n"
          + "8. Directed Graph + BFS  (KitchenGraph)\n"
          + "   - Models kitchen pipeline as a DAG\n"
          + "   - BFS gives pipeline stage order\n\n"
          + "9. Scoring Model  (PredictiveDelaySystem)\n"
          + "   - Predicts delay risk from 3 live inputs\n\n"
          + "10. Weighted Formula  (FreshnessCalculator)\n"
          + "    - score = 100 - prepTime*0.5\n"
          + "             - deliveryTime*0.7 + packaging\n"
        );

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(C_MANTLE);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BASE);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // ═════════════════════════════════════════════════════════════
    //  BOTTOM BAR
    // ═════════════════════════════════════════════════════════════
    private DashboardStatsPanel buildBottomBar() {
        statsPanel = new DashboardStatsPanel();
        return statsPanel;
    }

    // ═════════════════════════════════════════════════════════════
    //  DIALOGS
    // ═════════════════════════════════════════════════════════════

    // ── Add Order ─────────────────────────────────────────────────
    private void openAddOrderDialog(boolean vip) {
        JDialog dlg = styledDialog("➕  " + (vip ? "VIP" : "Normal") + " Order", 460, 400);

        JTextField idField    = styledField(String.valueOf(nextOrderId));
        JTextField nameField  = styledField("");
        JTextField phoneField = styledField("");
        JTextField foodField  = styledField("");
        JTextField priceField = styledField("");

        String[] categories = {"Veg", "Non-Veg"};
        JComboBox<String> catBox = styledCombo(categories);

        String[] statuses = {"Received", "Cooking Started", "Packed", "Out for Delivery"};
        JComboBox<String> statusBox = styledCombo(statuses);

        JPanel form = formPanel(
            new String[]{"Order ID:", "Customer Name:", "Phone:", "Food Item:",
                         "Category:", "Price (Rs.):", "Status:"},
            new JComponent[]{idField, nameField, phoneField, foodField,
                             catBox, priceField, statusBox});
        dlg.add(form, BorderLayout.CENTER);

        JButton addBtn = actionBtn("Add Order", vip ? C_PEACH : C_BLUE);
        addBtn.addActionListener(e -> {
            try {
                int    id       = Integer.parseInt(idField.getText().trim());
                String customer = nameField.getText().trim();
                String phone    = phoneField.getText().trim();
                String food     = foodField.getText().trim();
                String cat      = (String) catBox.getSelectedItem();
                String status   = (String) statusBox.getSelectedItem();
                double price    = priceField.getText().trim().isEmpty()
                                  ? 0.0 : Double.parseDouble(priceField.getText().trim());

                if (customer.isEmpty() || food.isEmpty()) {
                    showErr(dlg, "Customer name and food item are required.");
                    return;
                }
                if (orderHashMap.exists(id)) {
                    showErr(dlg, "Order ID " + id + " already exists.");
                    return;
                }

                Order order = new Order(id, customer, phone, food, cat, price,
                                        status, vip, vip ? 10 : 3);
                addOrderToSystem(order);
                dlg.dispose();
            } catch (NumberFormatException ex) {
                showErr(dlg, "Order ID and Price must be valid numbers.");
            }
        });
        dlg.add(buttonRow(addBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Update Status ─────────────────────────────────────────────
    private void openUpdateStatusDialog() {
        JDialog dlg = styledDialog("🔄  Update Order Status", 380, 220);
        JTextField idField = styledField("");
        String[] statuses = {"Received", "Cooking Started", "Quality Check",
                             "Packed", "Out for Delivery", "Delivered", "Cancelled"};
        JComboBox<String> statusBox = styledCombo(statuses);

        dlg.add(formPanel(new String[]{"Order ID:", "New Status:"},
                          new JComponent[]{idField, statusBox}), BorderLayout.CENTER);
        JButton updBtn = actionBtn("Update", C_TEAL);
        updBtn.addActionListener(e -> {
            try {
                int    id = Integer.parseInt(idField.getText().trim());
                String ns = (String) statusBox.getSelectedItem();
                if (!orderHashMap.exists(id)) {
                    showErr(dlg, "Order #" + id + " not found."); return;
                }
                tablePanel.updateOrderStatus(id, ns);
                orderHashMap.updateStatus(id, ns);
                // Also update the linkedList copy
                Order o = linkedList.findById(id);
                if (o != null) o.status = ns;
                if ("Delivered".equals(ns)) { deliveredCount++; refreshStats(); }
                kitchenFlowPanel.highlight(ns);
                log("🔄  Order #" + id + " → " + ns);
                dlg.dispose();
            } catch (NumberFormatException ex) { showErr(dlg, "Invalid Order ID."); }
        });
        dlg.add(buttonRow(updBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Cancel Order ──────────────────────────────────────────────
    private void openCancelOrderDialog() {
        JDialog dlg = styledDialog("❌  Cancel / Remove Order", 360, 190);
        JTextField idField = styledField("");
        dlg.add(formPanel(new String[]{"Order ID:"}, new JComponent[]{idField}),
                BorderLayout.CENTER);
        JButton delBtn = actionBtn("Remove", C_RED);
        delBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                if (!orderHashMap.exists(id)) {
                    showErr(dlg, "Order #" + id + " not found."); return;
                }
                // Subtract revenue
                Order o = linkedList.findById(id);
                if (o != null) { totalRevenue -= o.price; linkedList.removeOrder(o); }
                tablePanel.removeOrder(id);
                orderHashMap.removeOrder(id);
                totalOrders = Math.max(0, totalOrders - 1);
                refreshStats();
                log("❌  Order #" + id + " removed from system.");
                dlg.dispose();
            } catch (NumberFormatException ex) { showErr(dlg, "Invalid Order ID."); }
        });
        dlg.add(buttonRow(delBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Freshness ─────────────────────────────────────────────────
    private void openFreshnessDialog() {
        JDialog dlg = styledDialog("🌿  Freshness Calculator", 430, 300);

        JSlider prepSlider  = styledSlider(1, 60, 10);
        JSlider delivSlider = styledSlider(1, 120, 15);
        JSlider packSlider  = styledSlider(1, 20, 8);

        JLabel pv = valueLabel("10 min");
        JLabel dv = valueLabel("15 min");
        JLabel kv = valueLabel("8 pts");

        prepSlider .addChangeListener(x -> pv.setText(prepSlider .getValue() + " min"));
        delivSlider.addChangeListener(x -> dv.setText(delivSlider.getValue() + " min"));
        packSlider .addChangeListener(x -> kv.setText(packSlider .getValue() + " pts"));

        JPanel center = sliderPanel(
            new String[]{"Prep Time:", "Delivery Time:", "Packaging Score:"},
            new JSlider[]{prepSlider, delivSlider, packSlider},
            new JLabel[] {pv, dv, kv});
        dlg.add(center, BorderLayout.CENTER);

        JButton calcBtn = actionBtn("Calculate", C_GREEN);
        calcBtn.addActionListener(e -> {
            double score = FreshnessCalculator.calculateFreshness(
                    prepSlider.getValue(), delivSlider.getValue(), packSlider.getValue());
            String label = FreshnessCalculator.getLabel(score);
            Color  col   = score >= 65 ? C_GREEN : score >= 40 ? C_YELLOW : C_RED;
            log("🌿  Freshness: " + String.format("%.1f%%", score) + "  " + label);
            showInfoColored(dlg, "Freshness Score",
                    String.format("Score: %.1f%%\n%s", score, label), col);
            dlg.dispose();
        });
        dlg.add(buttonRow(calcBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Fraud Check ───────────────────────────────────────────────
    private void openFraudDialog() {
        JDialog dlg = styledDialog("🕵️  Fraud Detection", 360, 200);
        JTextField idField = styledField("");
        dlg.add(formPanel(new String[]{"Order ID to Report Cancel:"},
                          new JComponent[]{idField}), BorderLayout.CENTER);
        JButton checkBtn = actionBtn("Check", C_RED);
        checkBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                FraudDetection.FraudResult res = fraudDetect.reportCancelledOrder(id);
                int count = fraudDetect.getCancelCount(id);
                String msg; Color col;
                switch (res) {
                    case HIGH_RISK -> {
                        msg = "HIGH RISK FRAUD!\nOrder #" + id
                            + " has been cancelled " + count + " times!";
                        col = C_RED;
                        log("🚨  HIGH RISK — Order #" + id + " (" + count + "x cancelled)");
                    }
                    case SUSPECTED_FRAUD -> {
                        msg = "Suspected Fraud\nOrder #" + id
                            + " cancelled " + count + " times.";
                        col = C_PEACH;
                        log("⚠️  Suspected fraud — Order #" + id);
                    }
                    default -> {
                        msg = "First cancellation recorded\nfor Order #" + id + ".";
                        col = C_GREEN;
                        log("✅  Cancellation recorded — Order #" + id);
                    }
                }
                showInfoColored(dlg, "Fraud Check", msg, col);
                dlg.dispose();
            } catch (NumberFormatException ex) { showErr(dlg, "Invalid Order ID."); }
        });
        dlg.add(buttonRow(checkBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Delivery Route ────────────────────────────────────────────
    private void openDeliveryGraphDialog() {
        JDialog dlg = styledDialog("🗺️  Delivery Route — Dijkstra's Algorithm", 500, 390);

        String[] cities = {"Restaurant", "Kitchen", "Hub", "Area1", "Area2", "Customer"};
        JComboBox<String> fromBox = styledCombo(cities);
        JComboBox<String> toBox   = styledCombo(cities);
        toBox.setSelectedIndex(cities.length - 1);

        JTextArea resultArea = new JTextArea(
            "Network:\n"
          + "  Restaurant -2km- Kitchen\n"
          + "  Kitchen    -5km- Hub\n"
          + "  Hub        -3km- Area1  -2km- Customer\n"
          + "  Hub        -7km- Area2  -4km- Customer\n\n"
          + "Select From / To and click 'Find Route'.");
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        resultArea.setBackground(C_MANTLE);
        resultArea.setForeground(C_SUBTEXT);
        resultArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel inner = new JPanel(new BorderLayout(0, 4));
        inner.setBackground(C_SURFACE);
        inner.add(formPanel(new String[]{"From:", "To:"}, new JComponent[]{fromBox, toBox}),
                  BorderLayout.NORTH);
        inner.add(resultArea, BorderLayout.CENTER);
        dlg.add(inner, BorderLayout.CENTER);

        JButton findBtn = actionBtn("🗺️  Find Route", C_MAUVE);
        findBtn.addActionListener(e -> {
            String from = (String) fromBox.getSelectedItem();
            String to   = (String) toBox.getSelectedItem();
            if (from.equals(to)) { showErr(dlg, "Source and destination must differ."); return; }
            String result = deliveryGraph.dijkstra(from, to);
            resultArea.setForeground(C_TEAL);
            resultArea.setText("Result:\n\n" + result);
            log("🗺️  " + result);
        });
        dlg.add(buttonRow(findBtn, actionBtn("Close", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Order Tree ────────────────────────────────────────────────
    private void openTreeDialog() {
        JDialog dlg = styledDialog("🌳  Order Category Tree", 480, 460);

        JPanel treeViz = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();

                // Edges
                g2.setColor(C_OVERLAY);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(w/2, 70,  w/4,   150); // root → Veg
                g2.drawLine(w/2, 70,  3*w/4, 150); // root → Non-Veg
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(w/4,   172, w/8,   252); // Veg → Delivered
                g2.drawLine(w/4,   172, 3*w/8, 252); // Veg → Cooking
                g2.drawLine(3*w/4, 172, 5*w/8, 252); // Non-Veg → Packed
                g2.drawLine(3*w/4, 172, 7*w/8, 252); // Non-Veg → Out for Delivery

                // Nodes
                drawTNode(g2, w/2,   50,  "All Orders",       C_BLUE);
                drawTNode(g2, w/4,   160, "Veg Orders",        C_GREEN);
                drawTNode(g2, 3*w/4, 160, "Non-Veg Orders",    C_PEACH);
                drawTNode(g2, w/8,   262, "Delivered",         C_TEAL);
                drawTNode(g2, 3*w/8, 262, "Cooking",           C_YELLOW);
                drawTNode(g2, 5*w/8, 262, "Packed",            C_MAUVE);
                drawTNode(g2, 7*w/8, 262, "Out for\nDelivery", C_RED);
            }
        };
        treeViz.setBackground(C_SURFACE);

        // Traversal chooser
        String[] modes = {"Pre-order (Root→L→R)", "In-order (L→Root→R)", "Post-order (L→R→Root)"};
        JComboBox<String> modeBox = styledCombo(modes);
        JTextArea traversalOut = new JTextArea(4, 20);
        traversalOut.setEditable(false);
        traversalOut.setFont(new Font("Consolas", Font.PLAIN, 12));
        traversalOut.setBackground(C_MANTLE);
        traversalOut.setForeground(C_TEAL);
        traversalOut.setBorder(new EmptyBorder(6, 8, 6, 8));

        JButton showBtn = actionBtn("Show Traversal", C_YELLOW);
        showBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            int sel = modeBox.getSelectedIndex();
            if (sel == 0) orderTree.displayTree(orderTree.root, sb);
            else if (sel == 1) orderTree.inOrder(orderTree.root, sb);
            else              orderTree.postOrder(orderTree.root, sb);
            traversalOut.setText(sb.toString().trim());
            log("🌳  " + modes[sel] + ":\n" + sb.toString().trim());
        });

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setBackground(C_SURFACE);
        bottom.setBorder(new EmptyBorder(8, 10, 8, 10));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBackground(C_SURFACE);
        row.add(modeBox); row.add(showBtn);
        bottom.add(row, BorderLayout.NORTH);
        bottom.add(new JScrollPane(traversalOut), BorderLayout.CENTER);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, treeViz, bottom);
        sp.setDividerLocation(310);
        sp.setDividerSize(3);
        dlg.add(sp, BorderLayout.CENTER);
        dlg.add(buttonRow(actionBtn("Close", C_BLUE, e -> dlg.dispose())), BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void drawTNode(Graphics2D g2, int x, int y, String label, Color color) {
        int nw = 110, nh = 34;
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
        g2.fillRoundRect(x - nw/2, y - nh/2, nw, nh, 14, 14);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x - nw/2, y - nh/2, nw, nh, 14, 14);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        String[] lines = label.split("\n");
        int lh = fm.getHeight();
        for (int i = 0; i < lines.length; i++) {
            int tx = x - fm.stringWidth(lines[i]) / 2;
            int ty = y - (lines.length - 1) * lh / 2 + i * lh + fm.getAscent() / 2;
            g2.setColor(color);
            g2.drawString(lines[i], tx, ty);
        }
    }

    // ── Predict Delay ─────────────────────────────────────────────
    private void openDelayDialog() {
        JDialog dlg = styledDialog("⏱️  Predict Delivery Delay", 430, 310);

        JSlider trafficSlider = styledSlider(1, 10, 5);
        JSlider weatherSlider = styledSlider(1, 10, 5);
        JSlider kitchenSlider = styledSlider(1, 10, 5);

        JLabel tv = valueLabel("5"); JLabel wv = valueLabel("5"); JLabel kv = valueLabel("5");
        trafficSlider.addChangeListener(x -> tv.setText(String.valueOf(trafficSlider.getValue())));
        weatherSlider.addChangeListener(x -> wv.setText(String.valueOf(weatherSlider.getValue())));
        kitchenSlider.addChangeListener(x -> kv.setText(String.valueOf(kitchenSlider.getValue())));

        dlg.add(sliderPanel(
            new String[]{"Traffic Level:", "Weather Level:", "Kitchen Load:"},
            new JSlider[]{trafficSlider, weatherSlider, kitchenSlider},
            new JLabel[] {tv, wv, kv}), BorderLayout.CENTER);

        JButton predBtn = actionBtn("Predict", C_PEACH);
        predBtn.addActionListener(e -> {
            PredictiveDelaySystem.DelayResult res = PredictiveDelaySystem.predict(
                    trafficSlider.getValue(), weatherSlider.getValue(), kitchenSlider.getValue());
            Color col = switch (res.risk) {
                case LOW      -> C_GREEN;
                case MEDIUM   -> C_YELLOW;
                case HIGH     -> C_PEACH;
                case CRITICAL -> C_RED;
            };
            String msg = res.risk + " RISK\n" + res.message
                       + "\nExtra time: +" + res.extraMinutes + " min";
            log("⏱️  " + res.risk + " — " + res.message);
            showInfoColored(dlg, "Delay Prediction", msg, col);
            dlg.dispose();
        });
        dlg.add(buttonRow(predBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Order Lookup ──────────────────────────────────────────────
    private void openLookupDialog() {
        JDialog dlg = styledDialog("🔍  Order Status Lookup", 360, 195);
        JTextField idField = styledField("");
        dlg.add(formPanel(new String[]{"Order ID:"}, new JComponent[]{idField}),
                BorderLayout.CENTER);
        JButton lookBtn = actionBtn("Lookup", C_TEAL);
        lookBtn.addActionListener(e -> {
            try {
                int    id     = Integer.parseInt(idField.getText().trim());
                String status = orderHashMap.getStatusValue(id);
                Color  col    = "Not Found".equals(status) ? C_RED : C_TEAL;
                log("🔍  Order #" + id + " → " + status);
                showInfoColored(dlg, "Order #" + id, "Status: " + status, col);
                dlg.dispose();
            } catch (NumberFormatException ex) { showErr(dlg, "Invalid Order ID."); }
        });
        dlg.add(buttonRow(lookBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Advance Stage ─────────────────────────────────────────────
    private void openAdvanceStageDialog() {
        JDialog dlg = styledDialog("🍳  Advance Order to Next Kitchen Stage", 380, 195);
        JTextField idField = styledField("");
        dlg.add(formPanel(new String[]{"Order ID:"}, new JComponent[]{idField}),
                BorderLayout.CENTER);
        JButton advBtn = actionBtn("Advance", C_YELLOW);
        advBtn.addActionListener(e -> {
            try {
                int   id = Integer.parseInt(idField.getText().trim());
                Order o  = linkedList.findById(id);
                if (o == null) { showErr(dlg, "Order #" + id + " not found."); return; }
                String next = kitchenGraph.nextStage(o.status);
                if (next == null) {
                    showInfoColored(dlg, "Stage", "Order #" + id + " is already at final stage: " + o.status, C_GREEN);
                    return;
                }
                o.status = next;
                tablePanel.updateOrderStatus(id, next);
                orderHashMap.updateStatus(id, next);
                if ("Delivered".equals(next)) { deliveredCount++; refreshStats(); }
                kitchenFlowPanel.highlight(next);
                log("🍳  Order #" + id + " advanced → " + next);
                dlg.dispose();
            } catch (NumberFormatException ex) { showErr(dlg, "Invalid Order ID."); }
        });
        dlg.add(buttonRow(advBtn, actionBtn("Cancel", C_OVERLAY, e -> dlg.dispose())),
                BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════
    //  QUEUE ACTIONS
    // ═════════════════════════════════════════════════════════════
    private void processNext() {
        Order o = normalQueue.processOrder();
        if (o == null) { log("📋  Normal queue is empty."); return; }
        log("📋  Processed: " + o);
        JOptionPane.showMessageDialog(this, "Processed:\n" + o, "Normal Queue", JOptionPane.INFORMATION_MESSAGE);
    }

    private void processVipNext() {
        Order o = priorityMgr.processPriorityOrder();
        if (o == null) { log("🏆  VIP queue is empty."); return; }
        log("🏆  VIP Processed: " + o);
        JOptionPane.showMessageDialog(this, "VIP Processed:\n" + o, "VIP Queue", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showQueueStatus() {
        String msg = "Normal Queue : " + normalQueue.size() + " order(s)\n"
                   + "VIP Queue    : " + priorityMgr.size() + " order(s)\n"
                   + "Next Normal  : " + (normalQueue.peek()  != null ? normalQueue.peek().toString()  : "—") + "\n"
                   + "Next VIP     : " + (priorityMgr.peek()  != null ? priorityMgr.peek().toString()  : "—");
        log("📊  Queue — Normal: " + normalQueue.size() + "  VIP: " + priorityMgr.size());
        JOptionPane.showMessageDialog(this, msg, "Queue Status", JOptionPane.INFORMATION_MESSAGE);
    }

    // ═════════════════════════════════════════════════════════════
    //  CORE DATA HELPERS
    // ═════════════════════════════════════════════════════════════
    private void addOrderToSystem(Order order) {
        linkedList.addOrder(order);
        orderHashMap.updateStatus(order.orderId, order.status);
        normalQueue.addOrder(order);
        if (order.vip) priorityMgr.addPriorityOrder(order);

        tablePanel.addOrder(order);

        totalOrders++;
        if (order.vip) vipOrders++;
        totalRevenue += order.price;
        nextOrderId = Math.max(nextOrderId, order.orderId) + 1;
        refreshStats();

        log((order.vip ? "⭐ VIP" : "➕  ") + " Order #" + order.orderId
            + "  " + order.customerName + "  |  " + order.foodItem
            + "  |  Rs." + String.format("%.0f", order.price)
            + "  [" + order.status + "]");
    }

    void refreshStats() {
        int active = totalOrders - deliveredCount;
        statsPanel.updateStats(totalOrders, vipOrders, active, deliveredCount, totalRevenue);
    }

    // ═════════════════════════════════════════════════════════════
    //  EXPORT
    // ═════════════════════════════════════════════════════════════
    private void exportOrdersCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("foodchain_orders.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(fc.getSelectedFile())) {
            pw.println("#,Order ID,Customer,Phone,Food Item,Category,Price,Status,Priority,VIP");
            javax.swing.table.DefaultTableModel m = tablePanel.getModel();
            for (int i = 0; i < m.getRowCount(); i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < m.getColumnCount(); j++) {
                    if (j > 0) sb.append(",");
                    sb.append("\"").append(m.getValueAt(i, j)).append("\"");
                }
                pw.println(sb);
            }
            log("⬇️  Exported " + m.getRowCount() + " orders → " + fc.getSelectedFile().getName());
            JOptionPane.showMessageDialog(this, "Export successful!", "Export", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showErr(this, "Export failed: " + ex.getMessage());
        }
    }

    // ═════════════════════════════════════════════════════════════
    //  WIDGET FACTORIES
    // ═════════════════════════════════════════════════════════════
    private JDialog styledDialog(String title, int w, int h) {
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(0, 0));
        dlg.getContentPane().setBackground(C_SURFACE);
        return dlg;
    }

    private JTextField styledField(String def) {
        JTextField f = new JTextField(def);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(C_MANTLE);
        f.setForeground(C_TEXT);
        f.setCaretColor(C_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_OVERLAY, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setBackground(C_MANTLE);
        box.setForeground(C_TEXT);
        box.setBorder(BorderFactory.createLineBorder(C_OVERLAY, 1, true));
        return box;
    }

    private JSlider styledSlider(int min, int max, int val) {
        JSlider s = new JSlider(min, max, val);
        s.setBackground(C_SURFACE);
        s.setForeground(C_TEXT);
        s.setPaintTicks(true);
        s.setPaintLabels(false);
        s.setMajorTickSpacing(Math.max(1, (max - min) / 5));
        return s;
    }

    private JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(C_BLUE);
        l.setPreferredSize(new Dimension(70, 20));
        return l;
    }

    private JButton actionBtn(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(C_BASE);
        btn.setBackground(accent);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(accent.brighter()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(accent); }
        });
        return btn;
    }

    private JButton actionBtn(String text, Color accent, ActionListener al) {
        JButton b = actionBtn(text, accent);
        b.addActionListener(al);
        return b;
    }

    private JPanel formPanel(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_SURFACE);
        p.setBorder(new EmptyBorder(14, 18, 10, 18));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setForeground(C_SUBTEXT);
            p.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            p.add(fields[i], gc);
        }
        return p;
    }

    private JPanel buttonRow(JButton... btns) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(C_SURFACE);
        for (JButton b : btns) p.add(b);
        return p;
    }

    private JPanel sliderPanel(String[] labels, JSlider[] sliders, JLabel[] vals) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_SURFACE);
        p.setBorder(new EmptyBorder(14, 18, 10, 18));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
            JLabel l = new JLabel(labels[i]);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            l.setForeground(C_SUBTEXT);
            l.setPreferredSize(new Dimension(145, 20));
            p.add(l, gc);
            gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            p.add(sliders[i], gc);
            gc.gridx = 2; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
            p.add(vals[i], gc);
        }
        return p;
    }

    // ═════════════════════════════════════════════════════════════
    //  MISC HELPERS
    // ═════════════════════════════════════════════════════════════
    void log(String msg) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + time + "]  " + msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void startClock() {
        new Timer(1000, e -> {
            String dt = new SimpleDateFormat("EEE, dd MMM yyyy  |  HH:mm:ss").format(new Date());
            clockLabel.setText(dt + "  ");
        }).start();
    }

    private DeliveryGraph buildSampleGraph() {
        DeliveryGraph g = new DeliveryGraph();
        g.addEdge("Restaurant", "Kitchen",  2);
        g.addEdge("Kitchen",    "Hub",      5);
        g.addEdge("Hub",        "Area1",    3);
        g.addEdge("Hub",        "Area2",    7);
        g.addEdge("Area1",      "Customer", 2);
        g.addEdge("Area2",      "Customer", 4);
        return g;
    }

    private String greeting() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (h < 12) return "Morning";
        if (h < 17) return "Afternoon";
        return "Evening";
    }

    private void showErr(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private void showErr(String msg) { showErr(this, msg); }

    private void showInfoColored(Component parent, String title, String msg, Color color) {
        JLabel lbl = new JLabel("<html><div style='font-size:13pt;color:rgb("
                + color.getRed() + "," + color.getGreen() + "," + color.getBlue()
                + ");'>" + msg.replace("\n", "<br>") + "</div></html>");
        JOptionPane.showMessageDialog(parent, lbl, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
