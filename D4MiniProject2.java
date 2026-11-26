import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.TreeSet;

public class D4MiniProject2 {

    static HashMap<Integer, Integer> inventory = new HashMap<>();

    static HashMap<Integer, String> productNames = new HashMap<>();

    static HashMap<Integer, String> productCategories = new HashMap<>();

    static HashMap<Integer, Double> productPrices = new HashMap<>();

    static HashSet<String> categories = new HashSet<>();

    static LinkedHashSet<String> recentProducts = new LinkedHashSet<>();

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("PRODUCT INVENTORY SYSTEM");
            System.out.println("1. Add Product");
            System.out.println("2. Display All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product Quantity");
            System.out.println("5. Sell Product");
            System.out.println("6. Remove Product");
            System.out.println("7. Add Product Category");
            System.out.println("8. Display Unique Categories");
            System.out.println("9. Display Sorted Categories");
            System.out.println("10. Display Recently Added Products");
            System.out.println("11. Generate Inventory Report");
            System.out.println("12. Exit");

            System.out.print("Enter Your Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    addProduct();
                    break;

                case 2:
                    displayProducts();
                    break;

                case 3:
                    searchProduct();
                    break;

                case 4:
                    updateProductQuantity();
                    break;

                case 5:
                    sellProduct();
                    break;

                case 6:
                    removeProduct();
                    break;

                case 7:
                    addProductCategory();
                    break;

                case 8:
                    displayUniqueCategories();
                    break;

                case 9:
                    displaySortedCategories();
                    break;

                case 10:
                    displayRecentlyAddedProducts();
                    break;

                case 11:
                    generateInventoryReport();
                    break;

                case 12:
                    System.out.println("\nThank you for using Product Inventory System!");
                    break;

                default:
                    System.out.println("\nInvalid choice!");
                    System.out.println("Please enter a number between 1 and 12.");
            }

        } while (choice != 12);

        sc.close();
    }

    static void addProduct() {

        System.out.println("ADD PRODUCT");

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (inventory.containsKey(id)) {
            System.out.println("Product ID already exists!");
            System.out.println("Please enter a different Product ID.");
            return;
        }

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        if (name.trim().isEmpty()) {
            System.out.println("Product name cannot be empty!");
            return;
        }

        System.out.print("Enter Product Category: ");
        String category = sc.nextLine();

        if (category.trim().isEmpty()) {
            System.out.println("Product category cannot be empty!");
            return;
        }

        System.out.print("Enter Product Price: ");
        double price = sc.nextDouble();

        if (price < 0) {
            System.out.println("Product price cannot be negative!");
            sc.nextLine();
            return;
        }

        System.out.print("Enter Available Quantity: ");
        int quantity = sc.nextInt();
        sc.nextLine();

        if (quantity < 0) {
            System.out.println("Product quantity cannot be negative!");
            return;
        }

        inventory.put(id, quantity);
        productNames.put(id, name);
        productCategories.put(id, category);
        productPrices.put(id, price);

        categories.add(category);

        recentProducts.add(name);

        System.out.println("\nProduct Added Successfully!");

        System.out.println("Product ID: " + id);
        System.out.println("Product Name: " + name);
        System.out.println("Category: " + category);
        System.out.println("Price: " + price);
        System.out.println("Quantity: " + quantity);
    }

    static void displayProducts() {

        System.out.println("PRODUCT INVENTORY");

        if (inventory.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        System.out.println("Id");
        System.out.println("Product");
        System.out.println("Category");
        System.out.println("Price");
        System.out.println("Quantity");


        for (Integer id : inventory.keySet()) {

            String name = productNames.get(id);
            String category = productCategories.get(id);
            double price = productPrices.get(id);
            int quantity = inventory.get(id);


            System.out.println("ID : " + id);
            System.out.println("Name : " + name);
            System.out.println("Category : " + category);
            System.out.println("Price : " + price);
            System.out.println("Quantity : " + quantity);


        }

        System.out.println("Total Products: " + inventory.size());
    }

    static void searchProduct() {

        System.out.println("\nSEARCH PRODUCT");

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (inventory.containsKey(id)) {

            System.out.println("\nProduct Found!");

            System.out.println("Product ID: " + id);
            System.out.println("Product Name: " + productNames.get(id));
            System.out.println("Category: " + productCategories.get(id));
            System.out.println("Price: " + productPrices.get(id));
            System.out.println("Available Quantity: " + inventory.get(id));

        } else {

            System.out.println("Product not found!");
        }
    }

    static void updateProductQuantity() {

        System.out.println("UPDATE PRODUCT QUANTITY");

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (!inventory.containsKey(id)) {
            System.out.println("Product not found!");
            return;
        }

        System.out.print("Enter Quantity to Add: ");
        int quantity = sc.nextInt();
        sc.nextLine();

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative!");
            return;
        }

        int currentQuantity = inventory.get(id);

        int newQuantity = currentQuantity + quantity;

        inventory.put(id, newQuantity);

        System.out.println("\nStock Updated Successfully!");

        System.out.println("Product: " + productNames.get(id));
        System.out.println("Previous Quantity: " + currentQuantity);
        System.out.println("Added Quantity: " + quantity);
        System.out.println("Available Quantity: " + newQuantity);
    }

    static void sellProduct() {

        System.out.println("SELL PRODUCT");

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (!inventory.containsKey(id)) {
            System.out.println("Product not found!");
            return;
        }

        System.out.print("Enter Quantity Sold: ");
        int soldQuantity = sc.nextInt();
        sc.nextLine();

        if (soldQuantity <= 0) {
            System.out.println("Quantity sold must be greater than 0!");
            return;
        }

        int availableQuantity = inventory.get(id);

        if (soldQuantity > availableQuantity) {

            System.out.println("\nSale Failed!");
            System.out.println("Insufficient stock!");
            System.out.println("Available Quantity: " + availableQuantity);

            return;
        }

        int remainingQuantity = availableQuantity - soldQuantity;

        inventory.put(id, remainingQuantity);

        System.out.println("\nSale Completed Successfully!");

        System.out.println("Product ID: " + id);
        System.out.println("Product: " + productNames.get(id));
        System.out.println("Quantity Sold: " + soldQuantity);
        System.out.println("Remaining Quantity: " + remainingQuantity);
    }

    static void removeProduct() {

        System.out.println("REMOVE PRODUCT");

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (!inventory.containsKey(id)) {
            System.out.println("Product not found!");
            return;
        }

        String productName = productNames.get(id);

        inventory.remove(id);
        productNames.remove(id);
        productCategories.remove(id);
        productPrices.remove(id);

        recentProducts.remove(productName);

        System.out.println("\nProduct Removed Successfully!");
        System.out.println("Product ID: " + id);
        System.out.println("Product Name: " + productName);
    }

    static void addProductCategory() {

        System.out.println("ADD PRODUCT CATEGORY");

        System.out.print("Enter Category Name: ");
        String category = sc.nextLine();

        if (category.trim().isEmpty()) {
            System.out.println("Category cannot be empty!");
            return;
        }

        if (categories.contains(category)) {

            System.out.println("Category already exists!");

        } else {

            categories.add(category);

            System.out.println("Category Added Successfully!");
        }
    }

    static void displayUniqueCategories() {

        System.out.println("PRODUCT CATEGORIES");

        if (categories.isEmpty()) {
            System.out.println("No categories available.");
            return;
        }

        for (String category : categories) {
            System.out.println(category);
        }

        System.out.println("Total Unique Categories: " + categories.size());
    }

    static void displaySortedCategories() {

        System.out.println("\n SORTED CATEGORIES ");

        if (categories.isEmpty()) {
            System.out.println("No categories available.");
            return;
        }

        TreeSet<String> sortedCategories =new TreeSet<>(categories);

        System.out.println("\nAlphabetical Order:");

        for (String category : sortedCategories) {
            System.out.println(category);
        }

        System.out.println("\nFirst Category: "
                + sortedCategories.first());

        System.out.println("Last Category: "
                + sortedCategories.last());

        System.out.println("\nDescending Order:");

        for (String category :
                sortedCategories.descendingSet()) {

            System.out.println(category);
        }
    }
    static void displayRecentlyAddedProducts() {

        System.out.println("RECENTLY ADDED PRODUCTS");

        if (recentProducts.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        System.out.println("Products in Insertion Order:");

        for (String product : recentProducts) {
            System.out.println(product);
        }

        System.out.println("Total Products: " + recentProducts.size());

        System.out.print("\nEnter Product Name to Search: ");
        String searchName = sc.nextLine();

        if (recentProducts.contains(searchName)) {

            System.out.println("Product Found: " + searchName);

        } else {

            System.out.println("Product Not Found!");
        }
    }

    static void generateInventoryReport() {
        System.out.println("INVENTORY REPORT");

        if (inventory.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        displayProducts();

        System.out.println("PRODUCTS BELOW 5");

        boolean found = false;

        for (Integer id : inventory.keySet()) {

            int quantity = inventory.get(id);

            if (quantity < 5) {

                System.out.println( "ID: " + id   + " | Product: " + productNames.get(id)   + " | Quantity: " + quantity);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No products have quantity below 5.");
        }

        int totalUnits = 0;

        for (Integer quantity : inventory.values()) {

            totalUnits += quantity;
        }

        System.out.println("\nTotal Product Units Available: " + totalUnits);

        int highestQuantity = -1;
        int highestProductId = -1;

        for (Integer id : inventory.keySet()) {

            int quantity = inventory.get(id);

            if (quantity > highestQuantity) {

                highestQuantity = quantity;
                highestProductId = id;
            }
        }
        System.out.println("HIGHEST STOCK PRODUCT");

        System.out.println("Product ID: " + highestProductId);

        System.out.println("Product Name: " + productNames.get(highestProductId));

        System.out.println("Available Quantity: " + highestQuantity);

        System.out.println("UNIQUE CATEGORIES");

        for (String category : categories) {

            System.out.println(category);
        }

        System.out.println("Total Unique Categories: " + categories.size());
    }
}
