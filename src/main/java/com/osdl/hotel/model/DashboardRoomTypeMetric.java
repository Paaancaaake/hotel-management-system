package com.osdl.hotel.model;

public class DashboardRoomTypeMetric {

    private final String roomTypeName;
    private final int totalRooms;
    private final int bookedRooms;
    private final double occupancyRate;
    private final double revenue;

    public DashboardRoomTypeMetric(
            String roomTypeName,
            int totalRooms,
            int bookedRooms,
            double occupancyRate,
            double revenue
    ) {
        this.roomTypeName = roomTypeName;
        this.totalRooms = totalRooms;
        this.bookedRooms = bookedRooms;
        this.occupancyRate = occupancyRate;
        this.revenue = revenue;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public int getBookedRooms() {
        return bookedRooms;
    }

    public double getOccupancyRate() {
        return occupancyRate;
    }

    public double getRevenue() {
        return revenue;
    }
}
