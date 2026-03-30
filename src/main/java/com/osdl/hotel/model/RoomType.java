package com.osdl.hotel.model;

public class RoomType {

    private String typeName;
    private String description;
    private int numberOfAdults;
    private double price;
    private int totalQuantity;

    public RoomType(String typeName, String description, int numberOfAdults, double price, int totalQuantity) {
        this.typeName = typeName;
        this.description = description;
        this.numberOfAdults = numberOfAdults;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getNumberOfAdults() {
        return numberOfAdults;
    }

    public void setNumberOfAdults(int numberOfAdults) {
        this.numberOfAdults = numberOfAdults;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}
