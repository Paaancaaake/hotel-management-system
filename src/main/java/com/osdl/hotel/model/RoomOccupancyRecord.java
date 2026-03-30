package com.osdl.hotel.model;

public class RoomOccupancyRecord {

    private final String bookingId;
    private final String roomTypeName;
    private final int roomNumber;
    private final boolean occupied;

    public RoomOccupancyRecord(String bookingId, String roomTypeName, int roomNumber, boolean occupied) {
        this.bookingId = bookingId;
        this.roomTypeName = roomTypeName;
        this.roomNumber = roomNumber;
        this.occupied = occupied;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }
}
