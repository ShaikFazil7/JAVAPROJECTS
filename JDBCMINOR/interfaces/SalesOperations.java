package interfaces;

import exception.InsufficientStockException;
import model.CartItem;
import model.Sale;
import model.SaleItem;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;

public interface SalesOperations {
    int checkout(Sale sale, List<CartItem> items) throws SQLException, InsufficientStockException;
    LinkedHashMap<Integer, Sale> getAllSales() throws SQLException;
    LinkedHashMap<Integer, Sale> getRecentSales(int limit) throws SQLException;
    Sale getSaleById(int saleId) throws SQLException;
    List<Sale> getSalesByCustomer(int customerId) throws SQLException;
    List<Sale> getSalesByPaymentMode(String mode) throws SQLException;
    List<SaleItem> getItemsBySale(int saleId) throws SQLException;
    List<SaleItem> getAllSaleItems() throws SQLException;
}
