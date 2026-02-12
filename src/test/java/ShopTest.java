import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ShopTest {

    private Shop shop;
    private Cashier cashier;
    private Goods foodItem;
    private Goods nonFoodItem;
    private Goods expiringItem;

    @BeforeEach
    public void setUp() {
        // Initialize shop with 30% food markup, 50% non-food markup, 7 days discount window, 20% discount
        shop = new Shop("TestShop", 30, 50, 7, 20);

        // Create cashiers
        cashier = new Cashier("C001", "Alice", 2000);
        shop.addCashier(cashier);
        shop.addCashier(new Cashier("C002", "Bob", 2200));

        // Create desks
        shop.addDesk(new Desk(1));
        shop.addDesk(new Desk(2));

        // Create goods
        foodItem = new Goods("G001", "Milk", 1.00, "Food", LocalDate.now().plusDays(10), 50);
        nonFoodItem = new Goods("G002", "Shampoo", 2.00, "Non-food", LocalDate.now().plusDays(365), 30);
        expiringItem = new Goods("G003", "Bread", 1.00, "Food", LocalDate.now().plusDays(3), 100);

        shop.addGoods(foodItem);
        shop.addGoods(nonFoodItem);
        shop.addGoods(expiringItem);
    }

    @Test
    public void testShopCreation() {
        assertNotNull(shop);
        assertEquals(2, shop.getCashiers().size());
        assertEquals(2, shop.getDesks().size());
        assertEquals(3, shop.getInventory().size());
    }

    @Test
    public void testAddCashier() {
        Cashier newCashier = new Cashier("C003", "Charlie", 2500);
        shop.addCashier(newCashier);

        assertEquals(3, shop.getCashiers().size());
        assertTrue(shop.getCashiers().contains(newCashier));
    }

    @Test
    public void testAddDesk() {
        Desk newDesk = new Desk(3);
        shop.addDesk(newDesk);

        assertEquals(3, shop.getDesks().size());
        assertTrue(shop.getDesks().contains(newDesk));
    }

    @Test
    public void testAddGoods() {
        Goods newGoods = new Goods("G004", "Juice", 1.50, "Food", LocalDate.now().plusDays(7), 60);
        shop.addGoods(newGoods);

        assertEquals(4, shop.getInventory().size());
        assertTrue(shop.getInventory().containsKey("G004"));
    }

    @Test
    public void testSuccessfulSale() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 2); // 2 Milk

        Receipt receipt = shop.processSale(cashier, cart, 100.0);

        assertNotNull(receipt);
        assertEquals("001", receipt.getSerialNumber());
        assertTrue(receipt.getTotalAmount() > 0);
        assertEquals(48, foodItem.getQuantity()); // 50 - 2 = 48
        assertEquals(1, shop.getTotalReceiptsIssued());
    }

    @Test
    public void testInsufficientStockException() {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 100); // Request more than available (50)

        InsufficientStockException exception = assertThrows(
            InsufficientStockException.class,
            () -> shop.processSale(cashier, cart, 1000.0)
        );

        assertTrue(exception.getMessage().contains("Milk"));
        assertTrue(exception.getMessage().contains("Missing: 50"));
    }

    @Test
    public void testExpiredItemsCannotBeSold() {
        Goods expiredGoods = new Goods("G999", "ExpiredMilk", 1.00, "Food", LocalDate.now().minusDays(1), 10);
        shop.addGoods(expiredGoods);

        Map<String, Integer> cart = new HashMap<>();
        cart.put("G999", 1);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> shop.processSale(cashier, cart, 100.0)
        );

        assertTrue(exception.getMessage().contains("expired"));
    }

    @Test
    public void testInsufficientCustomerFunds() {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 2);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> shop.processSale(cashier, cart, 0.50) // Not enough money
        );

        assertTrue(exception.getMessage().contains("Insufficient customer funds"));
    }

    @Test
    public void testStockValidationBeforeSale() throws InsufficientStockException {
        int initialQuantity = foodItem.getQuantity();

        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 5);

        shop.processSale(cashier, cart, 100.0);

        assertEquals(initialQuantity - 5, foodItem.getQuantity());
    }

    @Test
    public void testMultipleItemsSale() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 2);  // Milk
        cart.put("G002", 1);  // Shampoo
        cart.put("G003", 3);  // Bread

        Receipt receipt = shop.processSale(cashier, cart, 100.0);

        assertNotNull(receipt);
        assertEquals(48, foodItem.getQuantity());      // 50 - 2
        assertEquals(29, nonFoodItem.getQuantity());   // 30 - 1
        assertEquals(97, expiringItem.getQuantity());  // 100 - 3
    }

    @Test
    public void testReceiptGeneration() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);

        Receipt receipt = shop.processSale(cashier, cart, 100.0);

        assertEquals("001", receipt.getSerialNumber());
        assertTrue(receipt.toFormattedString().contains("Alice"));
    }

    @Test
    public void testTotalTurnoverTracking() throws InsufficientStockException {
        assertEquals(0.0, shop.getTotalTurnover(), 0.01);

        Map<String, Integer> cart1 = new HashMap<>();
        cart1.put("G001", 1);
        Receipt receipt1 = shop.processSale(cashier, cart1, 100.0);

        double firstSaleAmount = receipt1.getTotalAmount();
        assertEquals(firstSaleAmount, shop.getTotalTurnover(), 0.01);

        Map<String, Integer> cart2 = new HashMap<>();
        cart2.put("G002", 1);
        Receipt receipt2 = shop.processSale(cashier, cart2, 100.0);

        double secondSaleAmount = receipt2.getTotalAmount();
        assertEquals(firstSaleAmount + secondSaleAmount, shop.getTotalTurnover(), 0.01);
    }

    @Test
    public void testReceiptCounter() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);

        Receipt receipt1 = shop.processSale(cashier, cart, 100.0);
        Receipt receipt2 = shop.processSale(cashier, cart, 100.0);
        Receipt receipt3 = shop.processSale(cashier, cart, 100.0);

        assertEquals("001", receipt1.getSerialNumber());
        assertEquals("002", receipt2.getSerialNumber());
        assertEquals("003", receipt3.getSerialNumber());
        assertEquals(3, shop.getTotalReceiptsIssued());
    }

    @Test
    public void testCalculateTotalExpenses() {
        // Salary expenses: 2000 + 2200 = 4200
        // Goods expenses: (1.00 * 50) + (2.00 * 30) + (1.00 * 100) = 50 + 60 + 100 = 210
        // Total: 4410
        double totalExpenses = shop.calculateTotalExpenses();
        assertEquals(4410.0, totalExpenses, 0.01);
    }

    @Test
    public void testCalculateTotalRevenue() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 2);

        Receipt receipt = shop.processSale(cashier, cart, 100.0);

        assertEquals(receipt.getTotalAmount(), shop.calculateTotalRevenue(), 0.01);
    }

    @Test
    public void testCalculateTotalProfit() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 10);

        shop.processSale(cashier, cart, 100.0);

        double revenue = shop.calculateTotalRevenue();
        double expenses = shop.calculateTotalExpenses();
        double profit = shop.calculateTotalProfit();

        assertEquals(revenue - expenses, profit, 0.01);
    }

    @Test
    public void testGetTotalReceiptsIssued() throws InsufficientStockException {
        assertEquals(0, shop.getTotalReceiptsIssued());

        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);

        shop.processSale(cashier, cart, 100.0);
        assertEquals(1, shop.getTotalReceiptsIssued());

        shop.processSale(cashier, cart, 100.0);
        assertEquals(2, shop.getTotalReceiptsIssued());
    }

    @Test
    public void testUnknownItemInCart() {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("UNKNOWN_ID", 5);

        assertThrows(InsufficientStockException.class, () -> {
            shop.processSale(cashier, cart, 100.0);
        });
    }

    @Test
    public void testReceiptSavedToFile() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);

        Receipt receipt = shop.processSale(cashier, cart, 100.0);

        // Check if file exists
        File receiptFile = new File("receipt_" + receipt.getSerialNumber() + ".txt");
        assertTrue(receiptFile.exists());

        // Clean up
        receiptFile.delete();
    }

    @Test
    public void testRetrieveReceiptById() throws InsufficientStockException {
        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);

        Receipt receipt = shop.processSale(cashier, cart, 100.0);
        String receiptId = receipt.getSerialNumber();

        String retrievedContent = shop.retrieveReceiptById(receiptId);

        assertTrue(retrievedContent.contains(receiptId));
        assertTrue(retrievedContent.contains("Alice"));
        assertTrue(retrievedContent.contains("Milk"));

        // Clean up
        new File("receipt_" + receiptId + ".txt").delete();
    }

    @Test
    public void testRetrieveNonExistentReceipt() {
        String result = shop.retrieveReceiptById("999");
        assertTrue(result.contains("not found"));
    }

    @Test
    public void testInventoryTracking() {
        assertEquals(3, shop.getInventory().size());
        assertTrue(shop.getInventory().containsKey("G001"));
        assertTrue(shop.getInventory().containsKey("G002"));
        assertTrue(shop.getInventory().containsKey("G003"));
    }

    @Test
    public void testReceiptListTracking() throws InsufficientStockException {
        assertTrue(shop.getReceipts().isEmpty());

        Map<String, Integer> cart = new HashMap<>();
        cart.put("G001", 1);
        shop.processSale(cashier, cart, 100.0);

        assertEquals(1, shop.getReceipts().size());
    }
}
