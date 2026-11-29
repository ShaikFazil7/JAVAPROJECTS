
package dao;

import interfaces.InventoryOperations;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import model.StockHistory;
import util.DBConnection;

public class InventoryDAO implements InventoryOperations {

    /** Used inside other DAO transactions (checkout, stock-in) so history is committed together with the stock change. */
    static void insertHistory(Connection c, int productId, String type, int qty) throws SQLException {
        String sql = "INSERT INTO stock_history(product_id, change_type, quantity, change_date) VALUES(?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, type);
            ps.setInt(3, qty);
            ps.setDate(4, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        }
    }

    @Override
    public boolean addStock(int productId, int qty) throws SQLException {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int rows;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET stock_quantity = stock_quantity + ? WHERE product_id = ?")) {
                    ps.setInt(1, qty);
                    ps.setInt(2, productId);
                    rows = ps.executeUpdate();
                }
                if (rows == 0) {
                    c.rollback();
                    return false;
                }
                insertHistory(c, productId, "STOCK_IN", qty);
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean setStock(int productId, int newQty) throws SQLException {
        if (newQty < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int current;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT stock_quantity FROM products WHERE product_id = ? FOR UPDATE")) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            return false;
                        }
                        current = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET stock_quantity = ? WHERE product_id = ?")) {
                    ps.setInt(1, newQty);
                    ps.setInt(2, productId);
                    ps.executeUpdate();
                }
                if (newQty != current) insertHistory(c, productId, "ADJUSTMENT", Math.abs(newQty - current));
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private List<StockHistory> history(String where, Integer productId) throws SQLException {
        String sql = "SELECT h.history_id, h.product_id, p.product_name, h.change_type, h.quantity, h.change_date "
                + "FROM stock_history h JOIN products p ON h.product_id = p.product_id "
                + where + " ORDER BY h.history_id";
        List<StockHistory> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (productId != null) ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new StockHistory(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                            rs.getInt(5), rs.getDate(6).toLocalDate()));
                }
            }
        }
        return list;
    }

    @Override
    public List<StockHistory> getStockHistory() throws SQLException {
        return history("", null);
    }

    @Override
    public List<StockHistory> getStockHistoryByProduct(int productId) throws SQLException {
        return history("WHERE h.product_id = ?", productId);
    }

    @Override
    public TreeMap<Integer, Integer> getStockQuantities() throws SQLException {
        TreeMap<Integer, Integer> map = new TreeMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT product_id, stock_quantity FROM products");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getInt(1), rs.getInt(2));
        }
        return map;
    }
}