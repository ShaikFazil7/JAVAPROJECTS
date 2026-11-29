
package service;

import dao.InventoryDAO;
import dao.ProductDAO;
import model.Product;
import model.StockHistory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;


public class ProductService {

    public static final int LOW_STOCK_LIMIT = 10;
    private static final int RECENT_LIMIT = 5;

    private final ProductDAO productDAO = new ProductDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    private ArrayList<Product> productList = new ArrayList<>();                    // all products
    private final HashMap<Integer, Product> productMap = new HashMap<>();          // search by ID
    private final TreeMap<Integer, Integer> stockMap = new TreeMap<>();            // productId -> stock
    private final LinkedHashSet<Integer> recentlyViewed = new LinkedHashSet<>();   // recently viewed IDs

    public void loadProducts() throws SQLException {
        productList = new ArrayList<>(productDAO.getAllProducts());
        productMap.clear();
        stockMap.clear();
        for (Product p : productList) {
            productMap.put(p.getProductId(), p);
            stockMap.put(p.getProductId(), p.getStockQuantity());
        }
        recentlyViewed.removeIf(id -> !productMap.containsKey(id));
    }

    public Product addProduct(String name, String category, double price, int stock, String supplier)
            throws SQLException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name cannot be empty.");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category cannot be empty.");
        if (price <= 0) throw new IllegalArgumentException("Price must be greater than zero.");
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        Product p = new Product(0, name.trim(), category.trim(), price, stock,
                (supplier == null || supplier.isBlank()) ? "Unknown" : supplier.trim());
        productDAO.addProduct(p);
        loadProducts();
        return p;
    }

    public List<Product> getAllProducts() { return new ArrayList<>(productList); }

    public Product findById(int id) {
        Product p = productMap.get(id);
        if (p != null) {
            recentlyViewed.remove(id);
            recentlyViewed.add(id);
            while (recentlyViewed.size() > RECENT_LIMIT) {
                Iterator<Integer> it = recentlyViewed.iterator();
                it.next();
                it.remove();
            }
        }
        return p;
    }

    public Product peek(int id) { return productMap.get(id); }

    public List<Product> getRecentlyViewed() {
        List<Product> list = new ArrayList<>();
        for (Integer id : recentlyViewed) {
            Product p = productMap.get(id);
            if (p != null) list.add(p);
        }
        return list;
    }

    public List<Product> findByCategory(String category) {
        List<Product> result = new ArrayList<>();
        for (Product p : productList) {
            if (p.getCategory().equalsIgnoreCase(category.trim())) result.add(p);
        }
        return result;
    }

    public boolean updatePrice(int id, double price) throws SQLException {
        if (price <= 0) throw new IllegalArgumentException("Price must be greater than zero.");
        boolean ok = productDAO.updatePrice(id, price);
        if (ok) loadProducts();
        return ok;
    }

    public boolean updateStock(int id, int newQty) throws SQLException {
        boolean ok = inventoryDAO.setStock(id, newQty);
        if (ok) loadProducts();
        return ok;
    }

    public boolean addStock(int id, int qty) throws SQLException {
        boolean ok = inventoryDAO.addStock(id, qty);
        if (ok) loadProducts();
        return ok;
    }

    public boolean deleteProduct(int id) throws SQLException {
        boolean ok = productDAO.deleteProduct(id);
        if (ok) loadProducts();
        return ok;
    }

    public List<Product> getLowStockProducts() {
        List<Product> result = new ArrayList<>();
        for (Product p : productList) {
            if (p.getStockQuantity() < LOW_STOCK_LIMIT) result.add(p);
        }
        return result;
    }

    public List<Product> getSortedByPrice() {
        List<Product> sorted = new ArrayList<>(productList);
        sorted.sort(Comparator.comparingDouble(Product::getPrice).thenComparing(Product::getProductName));
        return sorted;
    }

    public HashSet<String> getUniqueCategories() {
        HashSet<String> set = new HashSet<>();
        for (Product p : productList) set.add(p.getCategory());
        return set;
    }

    public TreeSet<Double> getUniquePrices() {
        TreeSet<Double> set = new TreeSet<>();
        for (Product p : productList) set.add(p.getPrice());
        return set;
    }

    public TreeMap<Integer, Integer> getStockMap() { return new TreeMap<>(stockMap); }

    public List<StockHistory> getStockHistory() throws SQLException { return inventoryDAO.getStockHistory(); }

    public List<StockHistory> getStockHistory(int productId) throws SQLException {
        return inventoryDAO.getStockHistoryByProduct(productId);
    }
}