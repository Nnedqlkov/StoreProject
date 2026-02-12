import org.junit.jupiter.api.Test;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

public class ReceiptTest {

    @Test
    public void testReceiptCreation() {
        Receipt receipt = new Receipt("001", "Alice");

        assertEquals("001", receipt.getSerialNumber());
        assertEquals(0.0, receipt.getTotalAmount(), 0.01);
    }

    @Test
    public void testAddItemToReceipt() {
        Receipt receipt = new Receipt("001", "Alice");

        receipt.addItem("Milk", 1.95, 2);
        assertEquals(3.90, receipt.getTotalAmount(), 0.01);
    }

    @Test
    public void testAddMultipleItems() {
        Receipt receipt = new Receipt("002", "Bob");

        receipt.addItem("Milk", 1.95, 2);    // 3.90
        receipt.addItem("Bread", 1.30, 1);   // 1.30
        receipt.addItem("Shampoo", 4.50, 1); // 4.50

        assertEquals(9.70, receipt.getTotalAmount(), 0.01);
    }

    @Test
    public void testReceiptSerialization() throws IOException, ClassNotFoundException {
        Receipt receipt = new Receipt("003", "Charlie");
        receipt.addItem("Water", 0.99, 5);
        receipt.addItem("Juice", 2.50, 2);

        // Serialize the receipt
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(receipt);
        oos.close();

        // Deserialize the receipt
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Receipt deserializedReceipt = (Receipt) ois.readObject();
        ois.close();

        // Verify the deserialized receipt
        assertEquals(receipt.getSerialNumber(), deserializedReceipt.getSerialNumber());
        assertEquals(receipt.getTotalAmount(), deserializedReceipt.getTotalAmount(), 0.01);
    }

    @Test
    public void testReceiptFormattedString() {
        Receipt receipt = new Receipt("004", "Diana");
        receipt.addItem("Apple", 0.50, 3);
        receipt.addItem("Orange", 0.75, 2);

        String formatted = receipt.toFormattedString();

        // Check that formatted string contains key information
        assertTrue(formatted.contains("004"));
        assertTrue(formatted.contains("Diana"));
        assertTrue(formatted.contains("Apple"));
        assertTrue(formatted.contains("Orange"));
        assertTrue(formatted.contains("TOTAL"));
    }

    @Test
    public void testReceiptWithZeroItems() {
        Receipt receipt = new Receipt("005", "Eve");

        assertEquals(0.0, receipt.getTotalAmount(), 0.01);
        assertNotNull(receipt.toFormattedString());
    }

    @Test
    public void testReceiptTotalCalculation() {
        Receipt receipt = new Receipt("006", "Frank");

        receipt.addItem("Item1", 10.00, 1);
        assertEquals(10.00, receipt.getTotalAmount(), 0.01);

        receipt.addItem("Item2", 5.50, 2);
        assertEquals(21.00, receipt.getTotalAmount(), 0.01);

        receipt.addItem("Item3", 3.33, 3);
        assertEquals(30.99, receipt.getTotalAmount(), 0.01);
    }

    @Test
    public void testReceiptSerialNumber() {
        Receipt receipt1 = new Receipt("001", "Alice");
        Receipt receipt2 = new Receipt("002", "Bob");
        Receipt receipt3 = new Receipt("100", "Charlie");

        assertEquals("001", receipt1.getSerialNumber());
        assertEquals("002", receipt2.getSerialNumber());
        assertEquals("100", receipt3.getSerialNumber());
    }

    @Test
    public void testReceiptImplementsSerializable() {
        Receipt receipt = new Receipt("007", "George");
        assertTrue(receipt instanceof Serializable);
    }
}
