package payment;

public class UpiPayment implements Payment {
    private final String reference;

    public UpiPayment(String reference) { this.reference = reference; }

    @Override
    public String getMode() { return "UPI"; }

    @Override
    public void processPayment(double amount) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("UPI reference cannot be empty.");
        }
        System.out.printf("UPI payment of Rs. %.2f successful (%s).%n", amount, reference);
    }
}
