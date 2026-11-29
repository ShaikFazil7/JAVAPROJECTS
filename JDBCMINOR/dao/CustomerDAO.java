
package dao;

import interfaces.CustomerOperations;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import util.DBConnection;

public class CustomerDAO implements CustomerOperations {

    private static final String SELECT = "SELECT customer_id, customer_name, phone, email, city FROM customers";

    private List<Customer> query(String sql, Object param) throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Customer(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }

    @Override
    public boolean addCustomer(Customer cu) throws SQLException {
        String sql = "INSERT INTO customers(customer_name, phone, email, city) VALUES(?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cu.getCustomerName());
            ps.setString(2, cu.getPhone());
            ps.setString(3, cu.getEmail());
            ps.setString(4, cu.getCity());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) cu.setCustomerId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Customer> getAllCustomers() throws SQLException {
        return query(SELECT + " ORDER BY customer_id", null);
    }

    @Override
    public Customer searchById(int customerId) throws SQLException {
        List<Customer> l = query(SELECT + " WHERE customer_id = ?", customerId);
        return l.isEmpty() ? null : l.get(0);
    }

    @Override
    public Customer searchByPhone(String phone) throws SQLException {
        List<Customer> l = query(SELECT + " WHERE phone = ?", phone);
        return l.isEmpty() ? null : l.get(0);
    }

    @Override
    public List<Customer> searchByCity(String city) throws SQLException {
        return query(SELECT + " WHERE LOWER(city) = LOWER(?) ORDER BY customer_id", city);
    }

    @Override
    public boolean updateCustomer(Customer cu) throws SQLException {
        String sql = "UPDATE customers SET customer_name=?, phone=?, email=?, city=? WHERE customer_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cu.getCustomerName());
            ps.setString(2, cu.getPhone());
            ps.setString(3, cu.getEmail());
            ps.setString(4, cu.getCity());
            ps.setInt(5, cu.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteCustomer(int customerId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM sales WHERE customer_id = ?")) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Customer " + customerId
                                + " has sales records and cannot be deleted.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
                ps.setInt(1, customerId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    @Override
    public int countCustomers() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM customers");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}