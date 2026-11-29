package interfaces;

import model.Product;
import java.sql.SQLException;
import java.util.List;

public interface ProductOperations {
    boolean addProduct(Product product) throws SQLException;
    List<Product> getAllProducts() throws SQLException;
    Product searchProduct(int productId) throws SQLException;
    List<Product> searchByCategory(String category) throws SQLException;
    List<Product> getLowStockProducts(int threshold) throws SQLException;
    boolean updatePrice(int productId, double newPrice) throws SQLException;
    boolean deleteProduct(int productId) throws SQLException;
}
