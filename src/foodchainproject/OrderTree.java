package foodchainproject;

/**
 * DSA: Binary Tree — categorises orders by type and status.
 *
 * Structure:
 *              All Orders
 *             /          \
 *         Veg           Non-Veg
 *        /   \           /    \
 *   Delivered Cooking  Packed  Out for Delivery
 */
class TreeNode {
    String   data;
    TreeNode left;
    TreeNode right;

    public TreeNode(String data) { this.data = data; }
}

public class OrderTree {

    TreeNode root;

    public OrderTree() {
        root             = new TreeNode("All Orders");
        root.left        = new TreeNode("Veg Orders");
        root.right       = new TreeNode("Non-Veg Orders");
        root.left.left   = new TreeNode("Delivered");
        root.left.right  = new TreeNode("Cooking");
        root.right.left  = new TreeNode("Packed");
        root.right.right = new TreeNode("Out For Delivery");
    }

    /** Pre-order traversal (root → left → right). */
    public void displayTree(TreeNode node, StringBuilder output) {
        if (node == null) return;
        output.append(node.data).append("\n");
        displayTree(node.left,  output);
        displayTree(node.right, output);
    }

    /** In-order traversal (left → root → right). */
    public void inOrder(TreeNode node, StringBuilder output) {
        if (node == null) return;
        inOrder(node.left, output);
        output.append(node.data).append("\n");
        inOrder(node.right, output);
    }

    /** Post-order traversal (left → right → root). */
    public void postOrder(TreeNode node, StringBuilder output) {
        if (node == null) return;
        postOrder(node.left,  output);
        postOrder(node.right, output);
        output.append(node.data).append("\n");
    }
}
