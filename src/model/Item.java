package model;

public class Item {

    private int itemId;
    private String description;
    private double price;
    private int quantity;
    private String creationDate;

    public Item(int itemId, String description, double price, int quantity, String creationDate) {
        setItemId(itemId);
        setDescription(description);
        setPrice(price);
        setQuantity(quantity);
        setCreationDate(creationDate);
    }
    public Item(){}

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public int getItemId() {
        return itemId;
    }

    public String getDescription() {
        return description;
    }


    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }


    public String getCreationDate() {
        return creationDate;
    }
    @Override
    public String toString(){
        return "Item ID: "+getItemId()+
                "Price :"+getPrice()+
                "Description: "+getDescription()+
                "Quantity: "+getQuantity()+
                "Creation Date :"+getCreationDate()+
                "\n";


    }
}
