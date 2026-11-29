package model;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() { return new ArrayList<>(items); }
    public boolean isEmpty() { return items.isEmpty(); }
    public CartItem findItem(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getProductId() == productId) return item;
        }
        return null;
    }
    public void addItem(CartItem item) { items.add(item); }
    public boolean removeItem(int productId) {
        return items.removeIf(item -> item.getProduct().getProductId() == productId);
    }
    public void clear() { items.clear(); }
    public double calculateTotal() {
        double total = 0;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }
}
