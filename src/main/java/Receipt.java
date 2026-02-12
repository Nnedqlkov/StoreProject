import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;

    private String serialNumber;
    private String cashierName;
    private LocalDateTime timestamp;
    private List<ReceiptItem> items;
    private double totalAmount;

    public Receipt(String serialNumber, String cashierName) {
        this.serialNumber = serialNumber;
        this.cashierName = cashierName;
        this.timestamp = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addItem(String itemName, double price, int quantity) {
        items.add(new ReceiptItem(itemName, price, quantity));
        totalAmount += price * quantity;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           RECEIPT\n");
        sb.append("========================================\n");
        sb.append("Serial Number: ").append(serialNumber).append("\n");
        sb.append("Cashier: ").append(cashierName).append("\n");
        sb.append("Date: ").append(timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("========================================\n");
        sb.append("ITEMS:\n");
        for (ReceiptItem item : items) {
            sb.append(String.format("  %-20s %2dx  $%.2f\n", item.itemName, item.quantity, item.price));
        }
        sb.append("========================================\n");
        sb.append(String.format("TOTAL: $%.2f\n", totalAmount));
        sb.append("========================================\n");
        return sb.toString();
    }

    private static class ReceiptItem implements Serializable {
        private static final long serialVersionUID = 1L;
        String itemName;
        double price;
        int quantity;

        ReceiptItem(String itemName, double price, int quantity) {
            this.itemName = itemName;
            this.price = price;
            this.quantity = quantity;
        }
    }
}
