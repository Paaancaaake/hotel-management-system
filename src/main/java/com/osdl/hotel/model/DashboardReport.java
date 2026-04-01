package com.osdl.hotel.model;

import java.time.LocalDate;
import java.util.List;

public class DashboardReport {

    private final LocalDate reportDate;
    private final int totalRooms;
    private final int bookedRooms;
    private final double occupancyRate;
    private final double revenue;
    private final double revPar;
    private final List<DashboardRoomTypeMetric> roomTypeMetrics;

    public DashboardReport(
            LocalDate reportDate,
            int totalRooms,
            int bookedRooms,
            double occupancyRate,
            double revenue,
            double revPar,
            List<DashboardRoomTypeMetric> roomTypeMetrics
    ) {
        this.reportDate = reportDate;
        this.totalRooms = totalRooms;
        this.bookedRooms = bookedRooms;
        this.occupancyRate = occupancyRate;
        this.revenue = revenue;
        this.revPar = revPar;
        this.roomTypeMetrics = roomTypeMetrics;
    }

    public LocalDate getReportDate() {
        return reportDate;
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

    public double getRevPar() {
        return revPar;
    }

    public List<DashboardRoomTypeMetric> getRoomTypeMetrics() {
        return roomTypeMetrics;
    }
}
