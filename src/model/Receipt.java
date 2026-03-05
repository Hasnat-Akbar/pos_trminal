package model;

public class Receipt {
    private int receiptNo;
    private  String receiptDate;
    private  int orderNo;
    private double amount;

    public Receipt(int receiptNo,String receiptDate,int orderNo,double amount){
        setReceiptNo(receiptNo);
        setReceiptDate(receiptDate);
        setOrderNo(orderNo);
        setAmount(amount);
    }
    public Receipt(){}

    public void setReceiptNo(int receiptNo) {
        this.receiptNo = receiptNo;
    }

    public void setReceiptDate(String receiptDate) {
        this.receiptDate = receiptDate;
    }

    public void setOrderNo(int orderNo) {
        this.orderNo = orderNo;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getReceiptNo() {
        return receiptNo;
    }

    public String getReceiptDate() {
        return receiptDate;
    }

    public double getAmount() {
        return amount;
    }

    public int getOrderNo() {
        return orderNo;
    }
}

