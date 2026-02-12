import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class GoodsTest {

    @Test
    public void testGoodsCreation() {
        Goods goods = new Goods("G001", "Milk", 1.50, "Food", LocalDate.now().plusDays(5), 50);

        assertEquals("G001", goods.getId());
        assertEquals("Milk", goods.getName());
        assertEquals(1.50, goods.getDeliveryPrice(), 0.01);
        assertEquals("Food", goods.getCategory());
        assertEquals(50, goods.getQuantity());
    }

    @Test
    public void testFoodMarkupCalculation() {
        Goods goods = new Goods("G001", "Milk", 1.00, "Food", LocalDate.now().plusDays(10), 50);

        // 30% markup: 1.00 + (1.00 * 0.30) = 1.30
        double sellingPrice = goods.calculateSellingPrice(30, 50, 7, 20);
        assertEquals(1.30, sellingPrice, 0.01);
    }

    @Test
    public void testNonFoodMarkupCalculation() {
        Goods goods = new Goods("G002", "Shampoo", 2.00, "Non-food", LocalDate.now().plusDays(365), 30);

        // 50% markup: 2.00 + (2.00 * 0.50) = 3.00
        double sellingPrice = goods.calculateSellingPrice(30, 50, 7, 20);
        assertEquals(3.00, sellingPrice, 0.01);
    }

    @Test
    public void testDiscountNearExpiration() {
        Goods goods = new Goods("G003", "Bread", 1.00, "Food", LocalDate.now().plusDays(3), 100);

        // 30% markup: 1.00 * 1.30 = 1.30
        // 20% discount because expiring in 3 days (< 7 days): 1.30 * 0.80 = 1.04
        double sellingPrice = goods.calculateSellingPrice(30, 50, 7, 20);
        assertEquals(1.04, sellingPrice, 0.01);
    }

    @Test
    public void testNoDiscountWhenNotNearExpiration() {
        Goods goods = new Goods("G004", "Cheese", 2.00, "Food", LocalDate.now().plusDays(15), 40);

        // 30% markup: 2.00 * 1.30 = 2.60, no discount
        double sellingPrice = goods.calculateSellingPrice(30, 50, 7, 20);
        assertEquals(2.60, sellingPrice, 0.01);
    }

    @Test
    public void testIsExpired() {
        Goods expiredGoods = new Goods("G005", "OldMilk", 1.00, "Food", LocalDate.now().minusDays(1), 10);
        assertTrue(expiredGoods.isExpired());

        Goods freshGoods = new Goods("G006", "FreshMilk", 1.00, "Food", LocalDate.now().plusDays(5), 10);
        assertFalse(freshGoods.isExpired());
    }

    @Test
    public void testReduceQuantity() {
        Goods goods = new Goods("G007", "Juice", 1.50, "Food", LocalDate.now().plusDays(10), 50);

        goods.reduceQuantity(10);
        assertEquals(40, goods.getQuantity());

        goods.reduceQuantity(20);
        assertEquals(20, goods.getQuantity());
    }

    @Test
    public void testSetQuantity() {
        Goods goods = new Goods("G008", "Water", 0.50, "Food", LocalDate.now().plusDays(180), 100);

        goods.setQuantity(75);
        assertEquals(75, goods.getQuantity());
    }

    @Test
    public void testDiscountOnExpirationDay() {
        Goods goods = new Goods("G009", "Yogurt", 1.00, "Food", LocalDate.now(), 20);

        // Item expires today (0 days until expiration, which is <= 7), should get discount
        // 30% markup: 1.00 * 1.30 = 1.30
        // 20% discount: 1.30 * 0.80 = 1.04
        double sellingPrice = goods.calculateSellingPrice(30, 50, 7, 20);
        assertEquals(1.04, sellingPrice, 0.01);
    }
}
