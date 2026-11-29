package exception;

public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String productName, int requested, int available) {
        super("Insufficient stock for '" + productName + "' (requested " + requested
                + ", available " + available + ").");
    }
}
