package interfaces;

import model.StockHistory;
import java.sql.SQLException;
import java.util.List;
import java.util.TreeMap;

public interface InventoryOperations {
    boolean addStock(int productId, int quantity) throws SQLException;
    boolean setStock(int productId, int newQuantity) throws SQLException;
    List<StockHistory> getStockHistory() throws SQLException;
    List<StockHistory> getStockHistoryByProduct(int productId) throws SQLException;
    TreeMap<Integer, Integer> getStockQuantities() throws SQLException;
}
