
package service;

import dao.CustomerDAO;
import model.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO dao = new CustomerDAO();

    private void validate(String name, String phone, String email) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Customer name cannot be empty.");
        if (phone == null || !phone.matches("\\d{10}"))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        if (email != null && !email.isBlank() && !email.matches("[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+"))
            throw new IllegalArgumentException("Invalid email address.");
    }

    private String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }

    public Customer register(String name, String phone, String email, String city) throws SQLException {
        validate(name, phone, email);
        if (dao.searchByPhone(phone) != null)
            throw new IllegalArgumentException("A customer with phone " + phone + " already exists.");
        Customer c = new Customer(0, name.trim(), phone, blankToNull(email), blankToNull(city));
        dao.addCustomer(c);
        return c;
    }

    public List<Customer> getAll() throws SQLException { return dao.getAllCustomers(); }
    public Customer findById(int id) throws SQLException { return dao.searchById(id); }
    public Customer findByPhone(String phone) throws SQLException { return dao.searchByPhone(phone); }
    public List<Customer> findByCity(String city) throws SQLException { return dao.searchByCity(city); }
    public int count() throws SQLException { return dao.countCustomers(); }

    public boolean update(Customer c) throws SQLException {
        validate(c.getCustomerName(), c.getPhone(), c.getEmail());
        Customer other = dao.searchByPhone(c.getPhone());
        if (other != null && other.getCustomerId() != c.getCustomerId())
            throw new IllegalArgumentException("Phone " + c.getPhone() + " belongs to another customer.");
        return dao.updateCustomer(c);
    }

    public boolean delete(int id) throws SQLException { return dao.deleteCustomer(id); }
}