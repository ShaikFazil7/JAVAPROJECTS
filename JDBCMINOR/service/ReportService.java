package service;

import dao.SalesDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import model.Product;
import model.Sale;
import model.SaleItem;
import model.StockHistory;
import util.Printer;

public class ReportService {

    private final SalesDAO salesDAO = new SalesDAO();
    private final ProductService productService;

    public ReportService(ProductService productService) {
        this.productService = productService;
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    public LinkedHashMap<Integer, Sale> getAllSales() throws SQLException { return salesDAO.getAllSales(); }
    public Sale getSale(int id) throws SQLException { return salesDAO.getSaleById(id); }
    public List<Sale> getCustomerSales(int customerId) throws SQLException { return salesDAO.getSalesByCustomer(customerId); }
    public List<SaleItem> getSaleItems(int saleId) throws SQLException { return salesDAO.getItemsBySale(saleId); }
    public List<Sale> getSalesByMode(String mode) throws SQLException { return salesDAO.getSalesByPaymentMode(mode); }
    public LinkedHashMap<Integer, Sale> getRecentSales(int n) throws SQLException { return salesDAO.getRecentSales(n); }

    public double totalRevenue() throws SQLException {
        double total = 0;
        for (Sale s : salesDAO.getAllSales().values()) total += s.getTotalAmount();
        return round2(total);
    }

    public double averageSale() throws SQLException {
        Map<Integer, Sale> sales = salesDAO.getAllSales();
        return sales.isEmpty() ? 0 : round2(totalRevenue() / sales.size());
    }

    public Sale highestSale() throws SQLException {
        Sale best = null;
        for (Sale s : salesDAO.getAllSales().values()) {
            if (best == null || s.getTotalAmount() > best.getTotalAmount()) best = s;
        }
        return best;
    }

    public int saleCount() throws SQLException { return salesDAO.getAllSales().size(); }


    public void inventoryReport() {
        System.out.println("\n===== TOTAL INVENTORY REPORT =====");
        List<Product> all = productService.getAllProducts();
        Printer.printProducts(all);
        int units = 0;
        double value = 0;
        for (Product p : all) {
            units += p.getStockQuantity();
            value += p.getStockQuantity() * p.getPrice();
        }
        System.out.printf("Products: %d | Units in stock: %d | Stock value: Rs. %.2f%n", all.size(), units, value);
    }

    public void lowStockReport() {
        System.out.println("\n===== LOW STOCK REPORT (stock below " + ProductService.LOW_STOCK_LIMIT + ") =====");
        Printer.printProducts(productService.getLowStockProducts());
    }

    public void categoryReport() {
        System.out.println("\n===== CATEGORY REPORT =====");
        System.out.println("Unique categories (HashSet): " + productService.getUniqueCategories());
        Map<String, Integer> counts = new TreeMap<>();
        for (Product p : productService.getAllProducts()) counts.merge(p.getCategory(), 1, Integer::sum);
        counts.forEach((cat, n) -> System.out.printf("  %-18s %d product(s)%n", cat, n));
    }

    public void revenueReport() throws SQLException {
        System.out.println("\n===== REVENUE REPORT =====");
        System.out.printf("Total transactions : %d%n", saleCount());
        System.out.printf("Total revenue      : Rs. %.2f%n", totalRevenue());
        System.out.printf("Average sale       : Rs. %.2f%n", averageSale());
        Sale top = highestSale();
        if (top != null) {
            System.out.printf("Highest sale       : Sale #%d - Rs. %.2f (%s)%n",
                    top.getSaleId(), top.getTotalAmount(), top.getCustomerName());
        }
    }

    private Map<Integer, Integer> quantitySold() throws SQLException {
        Map<Integer, Integer> qty = new HashMap<>();
        for (SaleItem i : salesDAO.getAllSaleItems()) qty.merge(i.getProductId(), i.getQuantity(), Integer::sum);
        return qty;
    }

    private String nameOf(int productId) {
        Product p = productService.peek(productId);
        return p == null ? "Product #" + productId : p.getProductName();
    }

    public void productSalesReport() throws SQLException {
        System.out.println("\n===== PRODUCT SALES REPORT =====");
        Map<Integer, Integer> sorted = new TreeMap<>(quantitySold());
        System.out.printf("%-5s %-34s %s%n", "ID", "Product", "Qty Sold");
        Printer.line();
        for (Map.Entry<Integer, Integer> e : sorted.entrySet()) {
            System.out.printf("%-5d %-34s %d%n", e.getKey(), nameOf(e.getKey()), e.getValue());
        }
    }

    public void bestSellersReport(int topN) throws SQLException {
        System.out.println("\n===== BEST SELLERS (top " + topN + ") =====");
        List<Map.Entry<Integer, Integer>> entries = new ArrayList<>(quantitySold().entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        int rank = 1;
        for (Map.Entry<Integer, Integer> e : entries) {
            if (rank > topN) break;
            System.out.println(rank++);
            System.out.println(nameOf(e.getKey()));
            System.out.println(e.getValue());
        }
    }

    public void customerReport() throws SQLException {
        System.out.println("\n===== CUSTOMER PURCHASE REPORT =====");
        Map<Integer, List<Sale>> byCustomer = new TreeMap<>();
        for (Sale s : salesDAO.getAllSales().values()) {
            byCustomer.computeIfAbsent(s.getCustomerId(), k -> new ArrayList<>()).add(s);
        }
        for (Map.Entry<Integer, List<Sale>> e : byCustomer.entrySet()) {
            double spent = 0;
            for (Sale s : e.getValue()) spent += s.getTotalAmount();
                    System.out.println(e.getKey());
                    System.out.println(e.getValue().get(0).getCustomerName());
                    System.out.println(e.getValue().size());
                    System.out.println(spent);
            Printer.printSales(e.getValue());
        }
    }

    public void paymentReport() throws SQLException {
        System.out.println("\n===== PAYMENT REPORT =====");
        Map<String, Double> totals = new TreeMap<>();
        Map<String, Integer> counts = new TreeMap<>();
        for (Sale s : salesDAO.getAllSales().values()) {
            totals.merge(s.getPaymentMode(), s.getTotalAmount(), Double::sum);
            counts.merge(s.getPaymentMode(), 1, Integer::sum);
        }
        for (Map.Entry<String, Double> e : totals.entrySet()) {
            System.out.println(e.getKey());
            System.out.println(counts.get(e.getKey()));
            System.out.println(e.getValue());
        }
    }

    public void recentTransactionsReport(int n) throws SQLException {
        System.out.println("RECENT TRANSACTIONS (latest " + n + ")");
        Printer.printSales(salesDAO.getRecentSales(n).values());
    }

    public void stockHistoryReport() throws SQLException {
        System.out.println("\n===== STOCK HISTORY REPORT (product-wise) =====");
        Map<Integer, List<StockHistory>> byProduct = new TreeMap<>();
        for (StockHistory h : productService.getStockHistory()) {
            byProduct.computeIfAbsent(h.getProductId(), k -> new ArrayList<>()).add(h);
        }
        for (Map.Entry<Integer, List<StockHistory>> e : byProduct.entrySet()) {
            int in = 0, out = 0;
            for (StockHistory h : e.getValue()) {
                if ("SALE".equals(h.getChangeType())) out += h.getQuantity();
                else in += h.getQuantity();
            }
                    System.out.println(e.getKey());
                    System.out.println(e.getValue().get(0).getProductName());
            Printer.printHistory(e.getValue());
        }
    }
}