package com.osdl.hotel.model;

public class RoomTypeFormInput {

    private final String typeName;
    private final String description;
    private final String numberOfAdults;
    private final String price;
    private final String totalQuantity;

    public RoomTypeFormInput(String typeName, String description, String numberOfAdults, String price, String totalQuantity) {
        this.typeName = typeName;
        this.description = description;
        this.numberOfAdults = numberOfAdults;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getDescription() {
        return description;
    }

    public String getNumberOfAdults() {
        return numberOfAdults;
    }

    public String getPrice() {
        return price;
    }

    public String getTotalQuantity() {
        return totalQuantity;
    }
}
