import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InsufficientStockExceptionTest {

    @Test
    public void testExceptionMessage() {
        InsufficientStockException exception = new InsufficientStockException("Milk", 10, 5);

        String expectedMessage = "Insufficient stock for Milk. Required: 10, Missing: 5";
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    public void testExceptionWithDifferentQuantities() {
        InsufficientStockException exception = new InsufficientStockException("Bread", 20, 3);

        String message = exception.getMessage();
        assertTrue(message.contains("Bread"));
        assertTrue(message.contains("Required: 20"));
        assertTrue(message.contains("Missing: 17"));
    }

    @Test
    public void testExceptionWithZeroAvailable() {
        InsufficientStockException exception = new InsufficientStockException("Juice", 5, 0);

        String message = exception.getMessage();
        assertTrue(message.contains("Juice"));
        assertTrue(message.contains("Required: 5"));
        assertTrue(message.contains("Missing: 5"));
    }

    @Test
    public void testExceptionIsThrowable() {
        InsufficientStockException exception = new InsufficientStockException("Water", 15, 10);

        assertThrows(InsufficientStockException.class, () -> {
            throw exception;
        });
    }

    @Test
    public void testExceptionMessageFormat() {
        InsufficientStockException exception = new InsufficientStockException("Shampoo", 8, 2);

        String message = exception.getMessage();
        // Verify the exact missing quantity calculation: 8 - 2 = 6
        assertTrue(message.contains("Missing: 6"));
    }

    @Test
    public void testExceptionInheritance() {
        InsufficientStockException exception = new InsufficientStockException("Item", 1, 0);

        assertTrue(exception instanceof Exception);
        assertTrue(exception instanceof Throwable);
    }
}
