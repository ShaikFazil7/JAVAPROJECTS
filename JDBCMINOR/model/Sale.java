package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private int saleId;
    private int customerId;
    private String customerName;
    private LocalDate saleDate;
    private double totalAmount;
    private String paymentMode;
    private final List<SaleItem> items = new ArrayList<>();

    public Sale(int saleId, int customerId, String customerName, LocalDate saleDate,
                double totalAmount, String paymentMode) {
        this.saleId = saleId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.paymentMode = paymentMode;
    }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public LocalDate getSaleDate() { return saleDate; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMode() { return paymentMode; }
    public List<SaleItem> getItems() { return items; }
    public void addItem(SaleItem item) { items.add(item); }
}
