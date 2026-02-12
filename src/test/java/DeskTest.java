import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DeskTest {

    @Test
    public void testDeskCreation() {
        Desk desk = new Desk(1);

        assertEquals(1, desk.getDeskNumber());
        assertNull(desk.getCurrentCashier());
        assertFalse(desk.isOccupied());
    }

    @Test
    public void testAssignCashierToDesk() {
        Desk desk = new Desk(1);
        Cashier cashier = new Cashier("C001", "Alice", 2000);

        desk.assignCashier(cashier);

        assertTrue(desk.isOccupied());
        assertNotNull(desk.getCurrentCashier());
        assertEquals("Alice", desk.getCurrentCashier().getName());
    }

    @Test
    public void testRemoveCashierFromDesk() {
        Desk desk = new Desk(2);
        Cashier cashier = new Cashier("C002", "Bob", 2200);

        desk.assignCashier(cashier);
        assertTrue(desk.isOccupied());

        desk.removeCashier();
        assertFalse(desk.isOccupied());
        assertNull(desk.getCurrentCashier());
    }

    @Test
    public void testSwitchCashierAtDesk() {
        Desk desk = new Desk(3);
        Cashier cashier1 = new Cashier("C001", "Alice", 2000);
        Cashier cashier2 = new Cashier("C002", "Bob", 2200);

        // Assign first cashier
        desk.assignCashier(cashier1);
        assertEquals("Alice", desk.getCurrentCashier().getName());

        // Switch to second cashier (requirement: cashiers can switch desks)
        desk.assignCashier(cashier2);
        assertEquals("Bob", desk.getCurrentCashier().getName());
        assertTrue(desk.isOccupied());
    }

    @Test
    public void testMultipleDesks() {
        Desk desk1 = new Desk(1);
        Desk desk2 = new Desk(2);
        Cashier cashier = new Cashier("C001", "Alice", 2000);

        desk1.assignCashier(cashier);
        assertTrue(desk1.isOccupied());
        assertFalse(desk2.isOccupied());

        // Only one cashier can work at a specific desk at a time
        assertEquals(1, desk1.getDeskNumber());
        assertEquals(2, desk2.getDeskNumber());
    }

    @Test
    public void testDeskIsOccupied() {
        Desk desk = new Desk(5);
        assertFalse(desk.isOccupied());

        desk.assignCashier(new Cashier("C001", "Alice", 2000));
        assertTrue(desk.isOccupied());
    }
}
