package interfaces;

import model.Customer;
import java.sql.SQLException;
import java.util.List;

public interface CustomerOperations {
    boolean addCustomer(Customer customer) throws SQLException;
    List<Customer> getAllCustomers() throws SQLException;
    Customer searchById(int customerId) throws SQLException;
    Customer searchByPhone(String phone) throws SQLException;
    List<Customer> searchByCity(String city) throws SQLException;
    boolean updateCustomer(Customer customer) throws SQLException;
    boolean deleteCustomer(int customerId) throws SQLException;
    int countCustomers() throws SQLException;
}
