package service;

import exception.InsufficientStockException;
import java.util.List;
import model.CartItem;
import model.Customer;
import model.Product;
import model.ShoppingCart;

public class CartService {

    private final ShoppingCart cart = new ShoppingCart();
    private Customer customer;

    public void selectCustomer(Customer c) { this.customer = c; }
    public Customer getCustomer() { return customer; }
    public ShoppingCart getCart() { return cart; }
    public List<CartItem> getItems() { return cart.getItems(); }
    public boolean isEmpty() { return cart.isEmpty(); }
    public double calculateTotal() { return cart.calculateTotal(); }

    public void addToCart(Product p, int qty) throws InsufficientStockException {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");
        CartItem existing = cart.findItem(p.getProductId());
        int already = existing == null ? 0 : existing.getQuantity();
        if (already + qty > p.getStockQuantity()) {
            throw new InsufficientStockException(p.getProductName(), already + qty, p.getStockQuantity());
        }
        if (existing != null) existing.setQuantity(already + qty);
        else cart.addItem(new CartItem(p, qty));
    }

    public void changeQuantity(int productId, int newQty) throws InsufficientStockException {
        CartItem item = cart.findItem(productId);
        if (item == null) throw new IllegalArgumentException("Product " + productId + " is not in the cart.");
        if (newQty <= 0) throw new IllegalArgumentException("Quantity must be at least 1 (use Remove to delete the item).");
        if (newQty > item.getProduct().getStockQuantity()) {
            throw new InsufficientStockException(item.getProduct().getProductName(), newQty,
                    item.getProduct().getStockQuantity());
        }
        item.setQuantity(newQty);
    }

    public boolean removeItem(int productId) { return cart.removeItem(productId); }

    public void clear() {
        cart.clear();
    }
}