import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Shop {
    private String name;
    private double foodMarkup;
    private double nonFoodMarkup;
    private int discountDays;
    private double discountPercent;

    private List<Cashier> cashiers;
    private List<Desk> desks;
    private Map<String, Goods> inventory; // ID -> Goods
    private List<Receipt> receipts;
    private int receiptCounter;
    private double totalTurnover;

    public Shop(String name, double foodMarkup, double nonFoodMarkup, int discountDays, double discountPercent) {
        this.name = name;
        this.foodMarkup = foodMarkup;
        this.nonFoodMarkup = nonFoodMarkup;
        this.discountDays = discountDays;
        this.discountPercent = discountPercent;

        this.cashiers = new ArrayList<>();
        this.desks = new ArrayList<>();
        this.inventory = new HashMap<>();
        this.receipts = new ArrayList<>();
        this.receiptCounter = 0;
        this.totalTurnover = 0;
    }

    public void addCashier(Cashier cashier) {
        cashiers.add(cashier);
    }

    public void addDesk(Desk desk) {
        desks.add(desk);
    }

    public void addGoods(Goods goods) {
        inventory.put(goods.getId(), goods);
    }

    public Receipt processSale(Cashier cashier, Map<String, Integer> cart, double customerFunds) throws InsufficientStockException {
        // Validate stock
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String goodsId = entry.getKey();
            int quantity = entry.getValue();
            Goods goods = inventory.get(goodsId);

            if (goods == null) {
                throw new InsufficientStockException("Unknown item", quantity, 0);
            }

            if (goods.isExpired()) {
                throw new IllegalStateException("Cannot sell expired item: " + goods.getName());
            }

            if (goods.getQuantity() < quantity) {
                throw new InsufficientStockException(goods.getName(), quantity, goods.getQuantity());
            }
        }

        // Calculate total
        double total = 0;
        Receipt receipt = new Receipt(generateSerialNumber(), cashier.getName());

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String goodsId = entry.getKey();
            int quantity = entry.getValue();
            Goods goods = inventory.get(goodsId);

            double sellingPrice = goods.calculateSellingPrice(foodMarkup, nonFoodMarkup, discountDays, discountPercent);
            receipt.addItem(goods.getName(), sellingPrice, quantity);
            total += sellingPrice * quantity;
        }

        // Check customer funds
        if (customerFunds < total) {
            throw new IllegalStateException("Insufficient customer funds");
        }

        // Complete sale
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String goodsId = entry.getKey();
            int quantity = entry.getValue();
            Goods goods = inventory.get(goodsId);
            goods.reduceQuantity(quantity);
        }

        receipts.add(receipt);
        totalTurnover += total;

        // Save receipt to file
        saveReceiptToFile(receipt);

        return receipt;
    }

    private String generateSerialNumber() {
        receiptCounter++;
        return String.format("%03d", receiptCounter);
    }

    private void saveReceiptToFile(Receipt receipt) {
        try (FileWriter writer = new FileWriter("receipt_" + receipt.getSerialNumber() + ".txt")) {
            writer.write(receipt.toFormattedString());
        } catch (IOException e) {
            System.err.println("Error saving receipt to file: " + e.getMessage());
        }
    }

    public double calculateTotalExpenses() {
        double salaryExpenses = cashiers.stream().mapToDouble(Cashier::getMonthlySalary).sum();
        double goodsExpenses = inventory.values().stream()
                .mapToDouble(g -> g.getDeliveryPrice() * g.getQuantity())
                .sum();
        return salaryExpenses + goodsExpenses;
    }

    public double calculateTotalRevenue() {
        return totalTurnover;
    }

    public double calculateTotalProfit() {
        return calculateTotalRevenue() - calculateTotalExpenses();
    }

    public int getTotalReceiptsIssued() {
        return receipts.size();
    }

    public double getTotalTurnover() {
        return totalTurnover;
    }

    public List<Cashier> getCashiers() {
        return cashiers;
    }

    public List<Desk> getDesks() {
        return desks;
    }

    public Map<String, Goods> getInventory() {
        return inventory;
    }

    public List<Receipt> getReceipts() {
        return receipts;
    }

    public String retrieveReceiptById(String receiptId) {
        String fileName = "receipt_" + receiptId + ".txt";
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString();
        } catch (IOException e) {
            return "Error: Receipt with ID " + receiptId + " not found.";
        }
    }
}
