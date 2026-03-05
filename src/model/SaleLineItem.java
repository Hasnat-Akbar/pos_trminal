package model;

public class SaleLineItem {
    private int lineNo;
    private int saleId;
    private int itemId;
    private int quantity;
    private double amount;

    public SaleLineItem(int lineNo, int saleId, int itemId, int quantity, double amount) {
        setLineNo(lineNo);
        setSaleId(saleId);
        setItemId(itemId);
        setQuantity(quantity);
        setAmount(amount);
    }

    public SaleLineItem() {

    }

    public void setLineNo(int lineNo) {
        this.lineNo = lineNo;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getLineNo() {
        return lineNo;
    }

    public int getSaleId() {
        return saleId;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return amount;
    }
}
