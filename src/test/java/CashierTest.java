import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CashierTest {

    @Test
    public void testCashierCreation() {
        Cashier cashier = new Cashier("C001", "Alice", 2000);

        assertEquals("C001", cashier.getId());
        assertEquals("Alice", cashier.getName());
        assertEquals(2000, cashier.getMonthlySalary(), 0.01);
    }

    @Test
    public void testCashierWithDifferentSalaries() {
        Cashier cashier1 = new Cashier("C001", "Alice", 2000);
        Cashier cashier2 = new Cashier("C002", "Bob", 2500);
        Cashier cashier3 = new Cashier("C003", "Charlie", 1800);

        assertEquals(2000, cashier1.getMonthlySalary(), 0.01);
        assertEquals(2500, cashier2.getMonthlySalary(), 0.01);
        assertEquals(1800, cashier3.getMonthlySalary(), 0.01);
    }

    @Test
    public void testCashierGetters() {
        Cashier cashier = new Cashier("C999", "TestUser", 3000);

        assertNotNull(cashier.getId());
        assertNotNull(cashier.getName());
        assertTrue(cashier.getMonthlySalary() > 0);
    }
}
