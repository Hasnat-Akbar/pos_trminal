package model;

public class Sale {
    private int saleId;
    private int  customerId;
    private String saleDate;
    private String status;

    public Sale(int saleId, int customerId, String Saledate, String status){
        setSaleId(saleId);
        setCustomerId(customerId);

        setStatus(status);


    }
    public Sale(){}

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getSaleId() {
        return saleId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public String getStatus() {
        return status;
    }
}
