package com.osdl.hotel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingItems {
    private final List<BookingItem> items;
    private final int numberOfAdults;

    public BookingItems(int numberOfAdults) {
        this.items = new ArrayList<>();
        this.numberOfAdults = numberOfAdults;
    }

    public void addItem(RoomType roomType, int quantity, LocalDate checkInDate, LocalDate checkOutDate) {
        if (quantity > 0) {
            items.add(new BookingItem(roomType, quantity, checkInDate, checkOutDate));
        }
    }

    public List<BookingItem> getItems() {
        return items;
    }

    public int getNumberOfAdults() {
        return numberOfAdults;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        return items.size();
    }

    public double getGrandSubtotal() {
        return items.stream().mapToDouble(BookingItem::getSubtotal).sum();
    }

    public double getGrandTaxAmount() {
        return items.stream().mapToDouble(BookingItem::getTaxAmount).sum();
    }

    public double getGrandTotal() {
        return getGrandSubtotal() + getGrandTaxAmount();
    }
}
