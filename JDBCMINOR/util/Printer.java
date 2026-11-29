package util;

import model.CartItem;
import model.Customer;
import model.Product;
import model.Sale;
import model.SaleItem;
import model.StockHistory;
import java.util.Collection;
import java.util.List;

public final class Printer {
    private Printer() {}

    public static void line() { System.out.println("------------------------------------------------"); }

    public static void printProducts(Collection<Product> products) {
        System.out.printf("%-5s %-30s %-18s %-10s %-8s %s%n",
                "ID", "Name", "Category", "Price", "Stock", "Supplier");
        line();
        for (Product p : products) {
            System.out.printf("%-5d %-30s %-18s Rs.%-7.2f %-8d %s%n",
                    p.getProductId(), p.getProductName(), p.getCategory(),
                    p.getPrice(), p.getStockQuantity(), p.getSupplier());
        }
    }

    public static void printCustomers(Collection<Customer> customers) {
        System.out.printf("%-5s %-24s %-12s %-28s %s%n",
                "ID", "Name", "Phone", "Email", "City");
        line();
        for (Customer c : customers) {
            System.out.printf("%-5d %-24s %-12s %-28s %s%n",
                    c.getCustomerId(), c.getCustomerName(), c.getPhone(),
                    c.getEmail() == null ? "-" : c.getEmail(),
                    c.getCity() == null ? "-" : c.getCity());
        }
    }

    public static void printCart(List<CartItem> items, double total) {
        System.out.printf("%-30s %-8s %-10s %s%n", "Product", "Qty", "Price", "Subtotal");
        line();
        for (CartItem item : items) {
            System.out.printf("%-30s %-8d Rs.%-8.2f Rs.%.2f%n",
                    item.getProduct().getProductName(), item.getQuantity(),
                    item.getProduct().getPrice(), item.getSubtotal());
        }
        System.out.printf("Cart total: Rs. %.2f%n", total);
    }

    public static void printSales(Collection<Sale> sales) {
        System.out.printf("%-8s %-20s %-12s %-12s %s%n",
                "Sale ID", "Customer", "Date", "Payment", "Total");
        line();
        for (Sale s : sales) {
            System.out.printf("%-8d %-20s %-12s %-12s Rs.%.2f%n",
                    s.getSaleId(), s.getCustomerName(), s.getSaleDate(),
                    s.getPaymentMode(), s.getTotalAmount());
        }
    }

    public static void printSaleItems(Collection<SaleItem> items) {
        System.out.printf("%-30s %-8s %-10s %s%n", "Product", "Qty", "Price", "Subtotal");
        line();
        for (SaleItem i : items) {
            System.out.printf("%-30s %-8d Rs.%-8.2f Rs.%.2f%n",
                    i.getProductName(), i.getQuantity(), i.getPrice(), i.getSubtotal());
        }
    }

    public static void printHistory(Collection<StockHistory> history) {
        System.out.printf("%-10s %-30s %-12s %-8s %s%n",
                "History ID", "Product", "Type", "Qty", "Date");
        line();
        for (StockHistory h : history) {
            System.out.printf("%-10d %-30s %-12s %-8d %s%n",
                    h.getHistoryId(), h.getProductName(), h.getChangeType(),
                    h.getQuantity(), h.getChangeDate());
        }
    }
}
