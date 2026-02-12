import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static Shop shop;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        initializeShop();

        System.out.println("Welcome to " + shop.getClass().getSimpleName() + " Management System");
        System.out.println("=".repeat(50));

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1:
                    addGoods();
                    break;
                case 2:
                    viewInventory();
                    break;
                case 3:
                    processSale();
                    break;
                case 4:
                    viewReports();
                    break;
                case 5:
                    manageCashiers();
                    break;
                case 6:
                    retrieveReceipt();
                    break;
                case 7:
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void initializeShop() {
        // Create shop with 30% food markup, 50% non-food markup, 7 days discount window, 20% discount
        shop = new Shop("MyShop", 30, 50, 7, 20);

        // Add cashiers
        shop.addCashier(new Cashier("C001", "Alice", 2000));
        shop.addCashier(new Cashier("C002", "Bob", 2200));

        // Add desks
        shop.addDesk(new Desk(1));
        shop.addDesk(new Desk(2));

        // Assign cashiers to desks
        shop.getDesks().get(0).assignCashier(shop.getCashiers().get(0));

        // Add sample goods
        shop.addGoods(new Goods("001", "Milk", 1.50, "Food", LocalDate.now().plusDays(5), 50));
        shop.addGoods(new Goods("002", "Bread", 1.00, "Food", LocalDate.now().plusDays(3), 100));
        shop.addGoods(new Goods("003", "Shampoo", 3.00, "Non-food", LocalDate.now().plusDays(365), 30));
    }

    private static void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Add Goods");
        System.out.println("2. View Inventory");
        System.out.println("3. Process Sale");
        System.out.println("4. View Reports");
        System.out.println("5. Manage Cashiers");
        System.out.println("6. Retrieve Receipt by ID");
        System.out.println("7. Exit");
        System.out.println("=".repeat(50));
    }

    private static void addGoods() {
        System.out.println("\n--- Add Goods ---");
        System.out.print("Enter ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        double deliveryPrice = getDoubleInput("Enter Delivery Price: ");
        System.out.print("Enter Category (Food/Non-food): ");
        String category = scanner.nextLine();
        int daysToExpire = getIntInput("Enter days until expiration: ");
        int quantity = getIntInput("Enter Quantity: ");

        LocalDate expirationDate = LocalDate.now().plusDays(daysToExpire);
        Goods goods = new Goods(id, name, deliveryPrice, category, expirationDate, quantity);
        shop.addGoods(goods);
        System.out.println("Goods added successfully!");
    }

    private static void viewInventory() {
        System.out.println("\n--- Inventory ---");
        System.out.println(String.format("%-10s %-20s %-12s %-15s %-12s %s",
            "ID", "Name", "Category", "Expiration", "Quantity", "Delivery Price"));
        System.out.println("-".repeat(90));

        for (Goods goods : shop.getInventory().values()) {
            System.out.println(String.format("%-10s %-20s %-12s %-15s %-12d $%.2f",
                goods.getId(),
                goods.getName(),
                goods.getCategory(),
                goods.getExpirationDate(),
                goods.getQuantity(),
                goods.getDeliveryPrice()));
        }
    }

    private static void processSale() {
        System.out.println("\n--- Process Sale ---");

        // Select cashier
        System.out.println("Available Cashiers:");
        for (int i = 0; i < shop.getCashiers().size(); i++) {
            Cashier c = shop.getCashiers().get(i);
            System.out.println((i + 1) + ". " + c.getName() + " (ID: " + c.getId() + ")");
        }
        int cashierIndex = getIntInput("Select Cashier: ") - 1;
        if (cashierIndex < 0 || cashierIndex >= shop.getCashiers().size()) {
            System.out.println("Invalid cashier selection.");
            return;
        }
        Cashier cashier = shop.getCashiers().get(cashierIndex);

        // Build cart
        Map<String, Integer> cart = new HashMap<>();
        boolean addingItems = true;
        while (addingItems) {
            System.out.print("Enter Goods ID (or 'done' to finish): ");
            String goodsId = scanner.nextLine();
            if (goodsId.equalsIgnoreCase("done")) {
                addingItems = false;
            } else {
                int quantity = getIntInput("Enter Quantity: ");
                cart.put(goodsId, cart.getOrDefault(goodsId, 0) + quantity);
            }
        }

        if (cart.isEmpty()) {
            System.out.println("No items in cart. Sale cancelled.");
            return;
        }

        double customerFunds = getDoubleInput("Enter Customer Funds: ");

        try {
            Receipt receipt = shop.processSale(cashier, cart, customerFunds);
            System.out.println("\n" + receipt.toFormattedString());
            System.out.println("Sale completed successfully!");
        } catch (InsufficientStockException e) {
            System.out.println("ERROR: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void viewReports() {
        System.out.println("\n--- Financial Reports ---");
        System.out.println("Total Receipts Issued: " + shop.getTotalReceiptsIssued());
        System.out.println("Total Turnover: $" + String.format("%.2f", shop.getTotalTurnover()));
        System.out.println("Total Expenses: $" + String.format("%.2f", shop.calculateTotalExpenses()));
        System.out.println("Total Revenue: $" + String.format("%.2f", shop.calculateTotalRevenue()));
        System.out.println("Total Profit: $" + String.format("%.2f", shop.calculateTotalProfit()));
    }

    private static void manageCashiers() {
        System.out.println("\n--- Cashier Management ---");
        System.out.println("1. View Cashiers");
        System.out.println("2. Add Cashier");
        System.out.println("3. Assign Cashier to Desk");
        int choice = getIntInput("Enter choice: ");

        switch (choice) {
            case 1:
                System.out.println("\nCashiers:");
                for (Cashier c : shop.getCashiers()) {
                    System.out.println("ID: " + c.getId() + ", Name: " + c.getName() + ", Salary: $" + c.getMonthlySalary());
                }
                break;
            case 2:
                System.out.print("Enter ID: ");
                String id = scanner.nextLine();
                System.out.print("Enter Name: ");
                String name = scanner.nextLine();
                double salary = getDoubleInput("Enter Monthly Salary: ");
                shop.addCashier(new Cashier(id, name, salary));
                System.out.println("Cashier added successfully!");
                break;
            case 3:
                System.out.println("Desks:");
                for (Desk d : shop.getDesks()) {
                    System.out.println("Desk " + d.getDeskNumber() + ": " +
                        (d.isOccupied() ? d.getCurrentCashier().getName() : "Empty"));
                }
                int deskNum = getIntInput("Enter Desk Number: ");
                System.out.println("Cashiers:");
                for (int i = 0; i < shop.getCashiers().size(); i++) {
                    System.out.println((i + 1) + ". " + shop.getCashiers().get(i).getName());
                }
                int cashierIndex = getIntInput("Select Cashier: ") - 1;

                Desk desk = shop.getDesks().stream()
                    .filter(d -> d.getDeskNumber() == deskNum)
                    .findFirst()
                    .orElse(null);

                if (desk != null && cashierIndex >= 0 && cashierIndex < shop.getCashiers().size()) {
                    desk.assignCashier(shop.getCashiers().get(cashierIndex));
                    System.out.println("Cashier assigned successfully!");
                } else {
                    System.out.println("Invalid selection.");
                }
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }

    private static double getDoubleInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        double value = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        return value;
    }

    private static void retrieveReceipt() {
        System.out.println("\n--- Retrieve Receipt ---");
        System.out.print("Enter Receipt ID (e.g., 001): ");
        String receiptId = scanner.nextLine();

        String receiptContent = shop.retrieveReceiptById(receiptId);
        System.out.println("\n" + receiptContent);
    }
}
