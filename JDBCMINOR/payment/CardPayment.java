package payment;

public class CardPayment implements Payment {
    private final String reference;

    public CardPayment(String reference) { this.reference = reference; }

    @Override
    public String getMode() { return "Card"; }

    @Override
    public void processPayment(double amount) {
        if (reference == null || !reference.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must contain exactly 16 digits.");
        }
        System.out.printf("Card payment of Rs. %.2f successful (ending %s).%n",
                amount, reference.substring(reference.length() - 4));
    }
}
