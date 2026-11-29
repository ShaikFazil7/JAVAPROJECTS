
package dao;

import exception.InsufficientStockException;
import interfaces.SalesOperations;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import model.CartItem;
import model.Sale;
import model.SaleItem;
import util.DBConnection;

public class SalesDAO implements SalesOperations {

    private static final String SELECT_SALE =
            "SELECT s.sale_id, s.customer_id, c.customer_name, s.sale_date, s.total_amount, s.payment_mode "
                    + "FROM sales s JOIN customers c ON s.customer_id = c.customer_id";

    private static final String SELECT_ITEM =
            "SELECT si.sale_item_id, si.sale_id, si.product_id, p.product_name, si.quantity, si.price, si.subtotal "
                    + "FROM sale_items si JOIN products p ON si.product_id = p.product_id";

    @Override
    public int checkout(Sale sale, List<CartItem> items) throws SQLException, InsufficientStockException {
        Connection c = null;
        try {
            c = DBConnection.getConnection();
            c.setAutoCommit(false);

            int saleId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO sales(customer_id, sale_date, total_amount, payment_mode) VALUES(?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, sale.getCustomerId());
                ps.setDate(2, Date.valueOf(sale.getSaleDate()));
                ps.setDouble(3, sale.getTotalAmount());
                ps.setString(4, sale.getPaymentMode());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Could not generate sale ID.");
                    saleId = keys.getInt(1);
                }
            }

            for (CartItem item : items) {
                int pid = item.getProduct().getProductId();
                int qty = item.getQuantity();

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO sale_items(sale_id, product_id, quantity, price, subtotal) VALUES(?,?,?,?,?)")) {
                    ps.setInt(1, saleId);
                    ps.setInt(2, pid);
                    ps.setInt(3, qty);
                    ps.setDouble(4, item.getProduct().getPrice());
                    ps.setDouble(5, item.getSubtotal());
                    ps.executeUpdate();
                }

                // The "AND stock_quantity >= ?" guard makes the stock check atomic with the update.
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET stock_quantity = stock_quantity - ? "
                                + "WHERE product_id = ? AND stock_quantity >= ?")) {
                    ps.setInt(1, qty);
                    ps.setInt(2, pid);
                    ps.setInt(3, qty);
                    if (ps.executeUpdate() == 0) {
                        throw new InsufficientStockException("Insufficient stock for '"
                                + item.getProduct().getProductName() + "' (requested " + qty
                                + "). Sale cancelled and rolled back.");
                    }
                }

                InventoryDAO.insertHistory(c, pid, "SALE", qty);
            }

            c.commit();
            return saleId;
        } catch (Exception e) {
            if (c != null) {
                try { c.rollback(); } catch (SQLException ignored) { }
            }
            throw e;
        } finally {
            if (c != null) {
                try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) { }
            }
        }
    }

    private List<Sale> querySales(String sql, Object param) throws SQLException {
        List<Sale> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Sale(rs.getInt(1), rs.getInt(2), rs.getString(3),
                            rs.getDate(4).toLocalDate(), rs.getDouble(5), rs.getString(6)));
                }
            }
        }
        return list;
    }

    private LinkedHashMap<Integer, Sale> toMap(List<Sale> sales) {
        LinkedHashMap<Integer, Sale> map = new LinkedHashMap<>();
        for (Sale s : sales) map.put(s.getSaleId(), s);
        return map;
    }

    @Override
    public LinkedHashMap<Integer, Sale> getAllSales() throws SQLException {
        return toMap(querySales(SELECT_SALE + " ORDER BY s.sale_id", null));
    }

    @Override
    public LinkedHashMap<Integer, Sale> getRecentSales(int limit) throws SQLException {
        // The LIMIT value is an int parameter, concatenated safely (not user text).
        return toMap(querySales(SELECT_SALE + " ORDER BY s.sale_date DESC, s.sale_id DESC LIMIT " + limit, null));
    }

    @Override
    public Sale getSaleById(int saleId) throws SQLException {
        List<Sale> l = querySales(SELECT_SALE + " WHERE s.sale_id = ?", saleId);
        return l.isEmpty() ? null : l.get(0);
    }

    @Override
    public List<Sale> getSalesByCustomer(int customerId) throws SQLException {
        return querySales(SELECT_SALE + " WHERE s.customer_id = ? ORDER BY s.sale_id", customerId);
    }

    @Override
    public List<Sale> getSalesByPaymentMode(String mode) throws SQLException {
        return querySales(SELECT_SALE + " WHERE LOWER(s.payment_mode) = LOWER(?) ORDER BY s.sale_id", mode);
    }

    private List<SaleItem> queryItems(String sql, Object param) throws SQLException {
        List<SaleItem> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SaleItem(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4),
                            rs.getInt(5), rs.getDouble(6), rs.getDouble(7)));
                }
            }
        }
        return list;
    }

    @Override
    public List<SaleItem> getItemsBySale(int saleId) throws SQLException {
        return queryItems(SELECT_ITEM + " WHERE si.sale_id = ? ORDER BY si.sale_item_id", saleId);
    }

    @Override
    public List<SaleItem> getAllSaleItems() throws SQLException {
        return queryItems(SELECT_ITEM + " ORDER BY si.sale_item_id", null);
    }
}