package foodchainproject;

public class Order {

    int     orderId;
    String  customerName;
    String  customerPhone;
    String  foodItem;
    String  category;      // "Veg" | "Non-Veg"
    double  price;
    String  status;
    boolean vip;
    int     priority;
    long    createdAt;     // System.currentTimeMillis()

    // 6-arg constructor (backward-compat with old call sites)
    public Order(int orderId, String customerName, String foodItem,
                 String status, boolean vip, int priority) {
        this(orderId, customerName, "", foodItem, "Veg", 0.0, status, vip, priority);
    }

    // Full constructor
    public Order(int orderId, String customerName, String customerPhone,
                 String foodItem, String category, double price,
                 String status, boolean vip, int priority) {
        this.orderId       = orderId;
        this.customerName  = customerName;
        this.customerPhone = customerPhone;
        this.foodItem      = foodItem;
        this.category      = category;
        this.price         = price;
        this.status        = (status != null) ? status : "Received";
        this.vip           = vip;
        this.priority      = priority;
        this.createdAt     = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "#" + orderId + " | " + customerName + " | " + foodItem
             + " | " + status + (vip ? " [VIP]" : "");
    }
}
