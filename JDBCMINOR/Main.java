import exception.InsufficientStockException;
import model.Admin;
import model.Customer;
import model.Product;
import model.Sale;
import model.StoreEmployee;
import model.User;
import payment.Payment;
import service.BillingService;
import service.CartService;
import service.CustomerService;
import service.ProductService;
import service.ReportService;
import util.DBConnection;
import util.Printer;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    @FunctionalInterface
    private interface Action { void run() throws Exception; }

    private static final Scanner sc = new Scanner(System.in);
    private static final ProductService productService = new ProductService();
    private static final CustomerService customerService = new CustomerService();
    private static final CartService cartService = new CartService();
    private static final BillingService billingService = new BillingService();
    private static final ReportService reportService = new ReportService(productService);
    private static User currentUser;


    public static void main(String[] args) {
        try (Connection ignored = DBConnection.getConnection()) {
            productService.loadProducts();
        } catch (SQLException e) {
            System.out.println("Cannot connect to the database: " + e.getMessage());
            System.out.println("Check MySQL is running, retail_store.sql was imported and DB_USER / DB_PASS are correct.");
            return;
        }
        chooseRole();

        while (true) {
            System.out.println("        SMART RETAIL STORE MANAGEMENT SYSTEM");
            System.out.println("1. Product Management");
            System.out.println("2. Customer Management");
            System.out.println("3. Shopping Cart");
            System.out.println("4. Generate Bill");
            System.out.println("5. Inventory Management");
            System.out.println("6. Sales History");
            System.out.println("7. Business Reports");
            System.out.println("8. Exit\n");
            switch (readInt("Enter Your Choice: ")) {
                case 1: productMenu(); break;
                case 2: customerMenu(); break;
                case 3: cartMenu(); break;
                case 4: safely(Main::checkout); break;
                case 5: inventoryMenu(); break;
                case 6: salesMenu(); break;
                case 7: reportsMenu(); break;
                case 8: System.out.println("Thank you for using Smart Retail Store. Goodbye!"); return;
                default: System.out.println("Invalid choice. Please enter 1-8.");
            }
        }
    }


    private static void safely(Action a) {
        try {
            a.run();
        } catch (InsufficientStockException e) {
            System.out.println("[Stock Error] " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Invalid] " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[Database Error] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static void requireDelete() {
        if (!currentUser.canDelete()) throw new IllegalStateException("Store employees are not allowed to delete records. Ask an Admin.");
    }

    private static void requireReports() {
        if (!currentUser.canViewReports()) throw new IllegalStateException("Business reports are available to Admin only.");
    }

    private static void chooseRole() {
        System.out.println("Login as:  1. Admin   2. Store Employee");
        int r = readInt("Choice: ");
        String name = readText("Your name: ");
        if (name.isEmpty()) name = "User";
        currentUser = (r == 1) ? new Admin(1, name) : new StoreEmployee(2, name);   // polymorphic reference
        currentUser.displayRole();
    }

    private static Product requireProduct(int id) {
        Product p = productService.findById(id);
        if (p == null) throw new IllegalArgumentException("No product found with ID " + id);
        return p;
    }

    private static Customer requireCustomer(int id) throws SQLException {
        Customer c = customerService.findById(id);
        if (c == null) throw new IllegalArgumentException("No customer found with ID " + id);
        return c;
    }


    private static void productMenu() {
        while (true) {
            System.out.println("\n========== PRODUCT MANAGEMENT ==========\n");
            System.out.println("1. Add Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. Display Products by Category");
            System.out.println("7. Display Low Stock Products");
            System.out.println("8. Back to Main Menu\n");
            int ch = readInt("Enter Your Choice: ");
            if (ch == 8) return;
            safely(() -> {
                switch (ch) {
                    case 1: addProduct(); break;
                    case 2: viewAllProducts(); break;
                    case 3: searchProduct(); break;
                    case 4: updateProduct(); break;
                    case 5: deleteProduct(); break;
                    case 6: productsByCategory(); break;
                    case 7: Printer.printProducts(productService.getLowStockProducts()); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void addProduct() throws SQLException {
        String name = readText("Product name: ");
        String category = readText("Category: ");
        double price = readDouble("Price: ");
        int stock = readInt("Opening stock: ");
        String supplier = readText("Supplier: ");
        Product p = productService.addProduct(name, category, price, stock, supplier);
        System.out.println("Product added with ID " + p.getProductId());
    }

    private static void viewAllProducts() {
        String sorted = readText("Sort by price? (y/n): ");
        Printer.printProducts(sorted.equalsIgnoreCase("y")
                ? productService.getSortedByPrice() : productService.getAllProducts());
        System.out.println("\nUnique prices (TreeSet, ascending): " + productService.getUniquePrices());
        List<Product> recent = productService.getRecentlyViewed();
        if (!recent.isEmpty()) {
            System.out.println("\nRecently viewed products (LinkedHashSet):");
            Printer.printProducts(recent);
        }
    }

    private static void searchProduct() {
        int mode = readInt("Search by 1. Product ID  2. Category : ");
        if (mode == 1) {
            Printer.printProducts(List.of(requireProduct(readInt("Product ID: "))));
        } else {
            Printer.printProducts(productService.findByCategory(readText("Category: ")));
        }
    }

    private static void updateProduct() throws SQLException {
        int id = readInt("Product ID: ");
        Product p = requireProduct(id);
        Printer.printProducts(List.of(p));
        int what = readInt("Update 1. Price  2. Stock quantity : ");
        if (what == 1) {
            productService.updatePrice(id, readDouble("New price: "));
            System.out.println("Price updated.");
        } else if (what == 2) {
            productService.updateStock(id, readInt("New stock quantity: "));
            System.out.println("Stock updated.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void deleteProduct() throws SQLException {
        requireDelete();
        int id = readInt("Product ID to delete: ");
        System.out.println(productService.deleteProduct(id) ? "Product deleted." : "No product found with ID " + id);
    }

    private static void productsByCategory() {
        System.out.println("Available categories (HashSet): " + productService.getUniqueCategories());
        Printer.printProducts(productService.findByCategory(readText("Category: ")));
    }


    private static void customerMenu() {
        while (true) {
            System.out.println("\n========== CUSTOMER MANAGEMENT ==========\n");
            System.out.println("1. Register Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Search Customer by ID");
            System.out.println("4. Search Customer by Phone");
            System.out.println("5. Update Customer");
            System.out.println("6. Delete Customer");
            System.out.println("7. Customers by City");
            System.out.println("8. Total Number of Customers");
            System.out.println("9. Back to Main Menu\n");
            int ch = readInt("Enter Your Choice: ");
            if (ch == 9) return;
            safely(() -> {
                switch (ch) {
                    case 1: registerCustomer(); break;
                    case 2: Printer.printCustomers(customerService.getAll()); break;
                    case 3: Printer.printCustomers(List.of(requireCustomer(readInt("Customer ID: ")))); break;
                    case 4: {
                        Customer c = customerService.findByPhone(readText("Phone: "));
                        if (c == null) System.out.println("No customer with that phone number.");
                        else Printer.printCustomers(List.of(c));
                        break;
                    }
                    case 5: updateCustomer(); break;
                    case 6: deleteCustomer(); break;
                    case 7: Printer.printCustomers(customerService.findByCity(readText("City: "))); break;
                    case 8: System.out.println("Total customers: " + customerService.count()); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static Customer registerCustomer() throws SQLException {
        String name = readText("Name: ");
        String phone = readText("Phone (10 digits): ");
        String email = readText("Email (optional): ");
        String city = readText("City: ");
        Customer c = customerService.register(name, phone, email, city);
        System.out.println("Customer registered with ID " + c.getCustomerId());
        return c;
    }

    private static void updateCustomer() throws SQLException {
        Customer c = requireCustomer(readInt("Customer ID: "));
        Printer.printCustomers(List.of(c));
        System.out.println("(press Enter to keep the current value)");
        String v = readText("Name [" + c.getCustomerName() + "]: ");
        if (!v.isEmpty()) c.setCustomerName(v);
        v = readText("Phone [" + c.getPhone() + "]: ");
        if (!v.isEmpty()) c.setPhone(v);
        v = readText("Email [" + c.getEmail() + "]: ");
        if (!v.isEmpty()) c.setEmail(v);
        v = readText("City [" + c.getCity() + "]: ");
        if (!v.isEmpty()) c.setCity(v);
        System.out.println(customerService.update(c) ? "Customer updated." : "Update failed.");
    }

    private static void deleteCustomer() throws SQLException {
        requireDelete();
        int id = readInt("Customer ID to delete: ");
        System.out.println(customerService.delete(id) ? "Customer deleted." : "No customer found with ID " + id);
    }


    private static void cartMenu() {
        while (true) {
            System.out.println("\n========== SHOPPING CART ==========\n");
            System.out.println("1. Select Customer");
            System.out.println("2. View Products");
            System.out.println("3. Add Product to Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Update Cart Quantity");
            System.out.println("6. Remove Cart Item");
            System.out.println("7. Calculate Total");
            System.out.println("8. Checkout");
            System.out.println("9. Back to Main Menu\n");
            Customer cu = cartService.getCustomer();
            System.out.println("Customer: " + (cu == null ? "(none selected)" : cu.getCustomerName() + " [ID " + cu.getCustomerId() + "]"));
            int ch = readInt("Enter Your Choice: ");
            if (ch == 9) return;
            safely(() -> {
                switch (ch) {
                    case 1: selectCustomer(); break;
                    case 2: Printer.printProducts(productService.getAllProducts()); break;
                    case 3: addToCart(); break;
                    case 4: viewCart(); break;
                    case 5: {
                        int id = readInt("Product ID in cart: ");
                        cartService.changeQuantity(id, readInt("New quantity: "));
                        System.out.println("Quantity updated.");
                        break;
                    }
                    case 6: {
                        int id = readInt("Product ID to remove: ");
                        System.out.println(cartService.removeItem(id) ? "Item removed." : "Item not in cart.");
                        break;
                    }
                    case 7: System.out.printf("Cart total: Rs. %.2f%n", cartService.calculateTotal()); break;
                    case 8: checkout(); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void selectCustomer() throws SQLException {
        int id = readInt("Customer ID (0 to register a new customer): ");
        Customer c = (id == 0) ? registerCustomer() : requireCustomer(id);
        cartService.selectCustomer(c);
        System.out.println("Selected customer: " + c.getCustomerName());
    }

    private static void addToCart() throws InsufficientStockException {
        if (cartService.getCustomer() == null) throw new IllegalStateException("Select a customer first (option 1).");
        Product p = requireProduct(readInt("Product ID: "));
        System.out.println(p.getProductName() + " - Rs. " + p.getPrice() + " - available: " + p.getStockQuantity());
        cartService.addToCart(p, readInt("Quantity: "));
        System.out.println("Added to cart.");
    }

    private static void viewCart() {
        Printer.printCart(cartService.getItems(), cartService.calculateTotal());
    }


    private static void checkout() throws Exception {
        Customer customer = cartService.getCustomer();
        if (customer == null) throw new IllegalStateException("Select a customer first (Shopping Cart > Select Customer).");
        if (cartService.isEmpty()) throw new IllegalStateException("Cart is empty. Add products first.");

        System.out.println("\n----- CHECKOUT for " + customer.getCustomerName() + " -----");
        viewCart();
        int mode = readInt("Payment mode  1. Cash  2. UPI  3. Card : ");
        String ref = null;
        if (mode == 2) ref = readText("UPI ID (e.g. name@upi): ");
        else if (mode == 3) ref = readText("16-digit card number: ");
        Payment payment = billingService.createPayment(mode, ref);

        if (!readText("Confirm payment of Rs. " + cartService.calculateTotal() + "? (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Checkout cancelled.");
            return;
        }
        Sale sale = billingService.checkout(customer, cartService.getCart(), payment);
        billingService.printReceipt(sale);
        cartService.clear();
        productService.loadProducts();
    }


    private static void inventoryMenu() {
        while (true) {
            System.out.println("\n========== INVENTORY MANAGEMENT ==========\n");
            System.out.println("1. View All Products");
            System.out.println("2. Add New Stock");
            System.out.println("3. Correct Stock Quantity");
            System.out.println("4. Low Stock Products");
            System.out.println("5. Search Products by Category");
            System.out.println("6. Stock Quantities (TreeMap)");
            System.out.println("7. Stock Change History");
            System.out.println("8. Back to Main Menu\n");
            int ch = readInt("Enter Your Choice: ");
            if (ch == 8) return;
            safely(() -> {
                switch (ch) {
                    case 1: Printer.printProducts(productService.getAllProducts()); break;
                    case 2: {
                        int id = readInt("Product ID: ");
                        int qty = readInt("Quantity to add: ");
                        System.out.println(productService.addStock(id, qty) ? "Stock added." : "No product found with ID " + id);
                        break;
                    }
                    case 3: {
                        int id = readInt("Product ID: ");
                        int qty = readInt("Correct stock quantity: ");
                        System.out.println(productService.updateStock(id, qty) ? "Stock corrected." : "No product found with ID " + id);
                        break;
                    }
                    case 4: Printer.printProducts(productService.getLowStockProducts()); break;
                    case 5: productsByCategory(); break;
                    case 6: {
                        System.out.printf("%-5s %-34s %s%n", "ID", "Product", "Stock");
                        Printer.line();
                        for (Map.Entry<Integer, Integer> e : productService.getStockMap().entrySet()) {
                            System.out.printf("%-5d %-34s %d%s%n", e.getKey(), productService.peek(e.getKey()).getProductName(),
                                    e.getValue(), e.getValue() < ProductService.LOW_STOCK_LIMIT ? "   <-- LOW STOCK" : "");
                        }
                        break;
                    }
                    case 7: {
                        int id = readInt("Product ID (0 for all products): ");
                        Printer.printHistory(id == 0 ? productService.getStockHistory() : productService.getStockHistory(id));
                        break;
                    }
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }


    private static void salesMenu() {
        while (true) {
            System.out.println("\n========== SALES HISTORY ==========\n");
            System.out.println("1. Display All Sales");
            System.out.println("2. Search Sale by ID");
            System.out.println("3. Customer Purchase History");
            System.out.println("4. Products in a Sale");
            System.out.println("5. Sales by Payment Mode");
            System.out.println("6. Sales Statistics (revenue, average, highest, count)");
            System.out.println("7. Recent Sales");
            System.out.println("8. Back to Main Menu\n");
            int ch = readInt("Enter Your Choice: ");
            if (ch == 8) return;
            safely(() -> {
                switch (ch) {
                    case 1: Printer.printSales(reportService.getAllSales().values()); break;
                    case 2: {
                        Sale s = reportService.getSale(readInt("Sale ID: "));
                        if (s == null) System.out.println("Sale not found.");
                        else Printer.printSales(List.of(s));
                        break;
                    }
                    case 3: Printer.printSales(reportService.getCustomerSales(readInt("Customer ID: "))); break;
                    case 4: Printer.printSaleItems(reportService.getSaleItems(readInt("Sale ID: "))); break;
                    case 5: Printer.printSales(reportService.getSalesByMode(readText("Payment mode (Cash/UPI/Card): "))); break;
                    case 6: reportService.revenueReport(); break;
                    case 7: Printer.printSales(reportService.getRecentSales(10).values()); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }


    private static void reportsMenu() {
        while (true) {
            System.out.println("\n========== BUSINESS REPORTS ==========\n");
            System.out.println("1. Total Inventory");
            System.out.println("2. Low Stock");
            System.out.println("3. Category Report");
            System.out.println("4. Revenue Report");
            System.out.println("5. Product Sales");
            System.out.println("6. Customer Report");
            System.out.println("7. Payment Report");
            System.out.println("8. Best Sellers");
            System.out.println("9. Recent Transactions");
            System.out.println("10. Stock History");
            System.out.println("11. Back to Main Menu\n");
            int ch = readInt("Enter Your Choice: ");
            if (ch == 11) return;
            safely(() -> {
                requireReports();
                switch (ch) {
                    case 1: reportService.inventoryReport(); break;
                    case 2: reportService.lowStockReport(); break;
                    case 3: reportService.categoryReport(); break;
                    case 4: reportService.revenueReport(); break;
                    case 5: reportService.productSalesReport(); break;
                    case 6: reportService.customerReport(); break;
                    case 7: reportService.paymentReport(); break;
                    case 8: reportService.bestSellersReport(5); break;
                    case 9: reportService.recentTransactionsReport(10); break;
                    case 10: reportService.stockHistoryReport(); break;
                    default: System.out.println("Invalid choice.");
                }
            });
        }
    }
}