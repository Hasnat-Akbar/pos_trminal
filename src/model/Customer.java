package model;

public class Customer {
    private int customerId;
    private String name;
    private String address;
    private String phone;
    private String email;
    private double amountPayable;
    private double salesLimit;

    public Customer(int customerId, String name, String address, String phone, String email, double amountPayable, double salesLimit) {
setCustomerId(customerId);
setName(name);
setAddress(address);
setPhone(phone);
setEmail(email);
setAmountPayable(amountPayable);
setSalesLimit(salesLimit);
    }

    public void setCustomerId(int customerId) {

        this.customerId = customerId;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setAddress(String address){
        this.address=address;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAmountPayable(double amountPayable) {
        this.amountPayable = amountPayable;
    }

    public void setSalesLimit(double salesLimit) {
        this.salesLimit = salesLimit;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public double getAmountPayable() {
        return amountPayable;
    }

    public double getSalesLimit() {
        return salesLimit;
    }
   @Override
   public String toString() {
       return "Customer ID: " + getCustomerId() +
               "Name: " + getName() +
               "Address: " + getAddress() +
               "Phone: " + getPhone() +
               "Email: " + getEmail() +
               "Amount Payable :" + getAmountPayable() +
               "Sales Limit :" + getSalesLimit()+
               "\n";

    }
}

