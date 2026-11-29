package model;

import java.time.LocalDate;

public class StockHistory {
    private final int historyId;
    private final int productId;
    private final String productName;
    private final String changeType;
    private final int quantity;
    private final LocalDate changeDate;

    public StockHistory(int historyId, int productId, String productName,
                        String changeType, int quantity, LocalDate changeDate) {
        this.historyId = historyId;
        this.productId = productId;
        this.productName = productName;
        this.changeType = changeType;
        this.quantity = quantity;
        this.changeDate = changeDate;
    }

    public int getHistoryId() { return historyId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getChangeType() { return changeType; }
    public int getQuantity() { return quantity; }
    public LocalDate getChangeDate() { return changeDate; }
}
