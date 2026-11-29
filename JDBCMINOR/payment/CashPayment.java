package payment;

public class CashPayment implements Payment {
    @Override
    public String getMode() { return "Cash"; }

    @Override
    public void processPayment(double amount) {
        System.out.printf("Cash payment of Rs. %.2f accepted.%n", amount);
    }
}
