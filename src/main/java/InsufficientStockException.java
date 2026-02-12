public class InsufficientStockException extends Exception {
    public InsufficientStockException(String itemName, int requiredQuantity, int availableQuantity) {
        super(String.format("Insufficient stock for %s. Required: %d, Missing: %d",
              itemName, requiredQuantity, (requiredQuantity - availableQuantity)));
    }
}
