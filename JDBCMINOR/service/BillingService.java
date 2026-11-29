
package service;

import dao.SalesDAO;
import exception.InsufficientStockException;
import java.sql.SQLException;
import java.time.LocalDate;
import model.CartItem;
import model.Customer;
import model.Sale;
import model.SaleItem;
import model.ShoppingCart;
import payment.CardPayment;
import payment.CashPayment;
import payment.Payment;
import payment.UpiPayment;

public class BillingService {

    private final SalesDAO salesDAO = new SalesDAO();

    public Payment createPayment(int choice, String reference) {
        switch (choice) {
            case 1: return new CashPayment();
            case 2: return new UpiPayment(reference);
            case 3: return new CardPayment(reference);
            default: throw new IllegalArgumentException("Invalid payment mode.");
        }
    }

    public Sale checkout(Customer customer, ShoppingCart cart, Payment payment)
            throws SQLException, InsufficientStockException {
        if (customer == null) throw new IllegalArgumentException("Select a customer first.");
        if (cart.isEmpty()) throw new IllegalArgumentException("Cart is empty.");

        double total = cart.calculateTotal();
        Sale sale = new Sale(0, customer.getCustomerId(), customer.getCustomerName(),
                LocalDate.now(), total, payment.getMode());

        payment.processPayment(total);                     
        int saleId = salesDAO.checkout(sale, cart.getItems());
        sale.setSaleId(saleId);

        for (CartItem ci : cart.getItems()) {
            sale.addItem(new SaleItem(0, saleId, ci.getProduct().getProductId(), ci.getProduct().getProductName(),
                    ci.getQuantity(), ci.getProduct().getPrice(), ci.getSubtotal()));
        }
        return sale;
    }

    public void printReceipt(Sale sale) {
        System.out.println();
        System.out.println("              SMART RETAIL STORE");
        System.out.println("                PURCHASE RECEIPT");
        System.out.println("Sale ID     : " + sale.getSaleId());
        System.out.println("Date        : " + sale.getSaleDate());
        System.out.println("Customer    : " + sale.getCustomerName() + " (ID " + sale.getCustomerId() + ")");
        System.out.printf("%-28s %-5s %-10s %s%n", "Item", "QTY", "Price", "SubTotal");
        for (SaleItem i : sale.getItems()) {
            String name = i.getProductName().length() > 26 ? i.getProductName().substring(0, 26) : i.getProductName();
            System.out.printf("%-28s %-5d %-10.2f %.2f%n",
                    name, i.getQuantity(), i.getPrice(), i.getSubtotal());
        }
        System.out.printf("TOTAL AMOUNT: %.2f%n", sale.getTotalAmount());
        System.out.println("Payment Mode: " + sale.getPaymentMode());
        System.out.println("Status      : SUCCESS - stock updated");
        System.out.println(" Thank you for shopping!");
    }
}