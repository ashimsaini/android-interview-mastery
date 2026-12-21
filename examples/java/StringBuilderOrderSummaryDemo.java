/**
 * Runnable StringBuilder example for an order summary.
 *
 * Run:
 *   javac StringBuilderOrderSummaryDemo.java
 *   java StringBuilderOrderSummaryDemo
 */
public class StringBuilderOrderSummaryDemo {

    public static void main(String[] args) {
        StringBuilder summary = new StringBuilder(128);

        summary.append("Order Details:");
        summary.append("\\nBurger - ₹150");
        summary.append("\\nPizza - ₹300");
        summary.append("\\nTotal - ₹450");

        System.out.println(summary);

        // Two references to the same mutable builder.
        StringBuilder sb = new StringBuilder("Order");
        StringBuilder alias = sb;

        // Capture the current content as an immutable String.
        String snapshot = sb.toString();

        alias.append(" #123");

        System.out.println("Builder: " + sb); // Order #123
        System.out.println("Same builder object: " + (alias == sb)); // true
        System.out.println("Snapshot: " + snapshot); // Order
    }
}
