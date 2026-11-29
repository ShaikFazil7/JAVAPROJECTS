package dao;

import interfaces.ProductOperations;
import model.Product;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements ProductOperations {

    private static final String SELECT =
            "SELECT product_id, product_name, category, price, stock_quantity, supplier FROM products";

    private Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("product_id"), rs.getString("product_name"), rs.getString("category"),
                rs.getDouble("price"), rs.getInt("stock_quantity"), rs.getString("supplier"));
    }

    private List<Product> query(String sql, Object param) throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public boolean addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products(product_name, category, price, stock_quantity, supplier) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getProductName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStockQuantity());
            ps.setString(5, p.getSupplier());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) p.setProductId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Product> getAllProducts() throws SQLException {
        return query(SELECT + " ORDER BY product_id", null);
    }

    @Override
    public Product searchProduct(int productId) throws SQLException {
        List<Product> list = query(SELECT + " WHERE product_id = ?", productId);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Product> searchByCategory(String category) throws SQLException {
        return query(SELECT + " WHERE LOWER(category) = LOWER(?) ORDER BY product_id", category);
    }

    @Override
    public List<Product> getLowStockProducts(int threshold) throws SQLException {
        return query(SELECT + " WHERE stock_quantity < ? ORDER BY stock_quantity, product_id", threshold);
    }

    @Override
    public boolean updatePrice(int productId, double newPrice) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE products SET price = ? WHERE product_id = ?")) {
            ps.setDouble(1, newPrice);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isReferencedBySales(int productId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM sale_items WHERE product_id = ?")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean deleteProduct(int productId) throws SQLException {
        if (isReferencedBySales(productId)) {
            throw new IllegalStateException("Product " + productId
                    + " is referenced by sales records and cannot be deleted.");
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }
}