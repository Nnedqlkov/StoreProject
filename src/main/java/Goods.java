import java.time.LocalDate;

public class Goods {
    private String id;
    private String name;
    private double deliveryPrice;
    private String category; // "Food" or "Non-food"
    private LocalDate expirationDate;
    private int quantity;

    public Goods(String id, String name, double deliveryPrice, String category, LocalDate expirationDate, int quantity) {
        this.id = id;
        this.name = name;
        this.deliveryPrice = deliveryPrice;
        this.category = category;
        this.expirationDate = expirationDate;
        this.quantity = quantity;
    }

    public double calculateSellingPrice(double foodMarkup, double nonFoodMarkup, int discountDays, double discountPercent) {
        double price = deliveryPrice;

        // Apply markup based on category
        if (category.equalsIgnoreCase("Food")) {
            price += price * (foodMarkup / 100.0);
        } else {
            price += price * (nonFoodMarkup / 100.0);
        }

        // Apply discount if close to expiration
        long daysUntilExpiration = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        if (daysUntilExpiration <= discountDays && daysUntilExpiration >= 0) {
            price -= price * (discountPercent / 100.0);
        }

        return price;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getDeliveryPrice() {
        return deliveryPrice;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void reduceQuantity(int amount) {
        this.quantity -= amount;
    }
}
