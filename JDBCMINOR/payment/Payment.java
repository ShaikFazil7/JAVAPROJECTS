package payment;

public interface Payment {
    String getMode();
    void processPayment(double amount);
}
