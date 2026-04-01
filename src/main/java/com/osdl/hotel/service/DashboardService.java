package com.osdl.hotel.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.osdl.hotel.model.BookingRecord;
import com.osdl.hotel.model.DashboardReport;
import com.osdl.hotel.model.DashboardRoomTypeMetric;
import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.repository.BookingFileRepository;

public class DashboardService {

    private final InventoryService inventoryService;
    private final BookingFileRepository bookingFileRepository;

    public DashboardService(
            InventoryService inventoryService,
            BookingFileRepository bookingFileRepository
    ) {
        this.inventoryService = inventoryService;
        this.bookingFileRepository = bookingFileRepository;
    }

    public DashboardReport generateDailyReport(LocalDate reportDate) {
        if (reportDate == null) {
            throw new IllegalArgumentException("Please select a date from the calendar.");
        }

        List<RoomType> roomTypes = inventoryService.getAllRoomTypes();
        List<BookingRecord> bookings = bookingFileRepository.readAll();

        Map<String, Integer> bookedRoomsByType = new HashMap<>();
        for (BookingRecord booking : bookings) {
            if (!isActiveOnDate(booking, reportDate)) {
                continue;
            }
            bookedRoomsByType.merge(booking.getRoomTypeName(), booking.getQuantity(), Integer::sum);
        }

        int totalRooms = roomTypes.stream().mapToInt(RoomType::getTotalQuantity).sum();
        int bookedRooms = 0;
        double totalRevenue = 0.0;
        List<DashboardRoomTypeMetric> roomTypeMetrics = new ArrayList<>();

        for (RoomType roomType : roomTypes) {
            int typeBookedRooms = bookedRoomsByType.getOrDefault(roomType.getTypeName(), 0);
            int typeTotalRooms = roomType.getTotalQuantity();
            double typeRevenue = calculateDailyRevenue(roomType, typeBookedRooms);
            double typeOccupancyRate = typeTotalRooms == 0 ? 0.0 : percentage(typeBookedRooms, typeTotalRooms);

            roomTypeMetrics.add(new DashboardRoomTypeMetric(
                    roomType.getTypeName(),
                    typeTotalRooms,
                    typeBookedRooms,
                    typeOccupancyRate,
                    typeRevenue
            ));

            bookedRooms += typeBookedRooms;
            totalRevenue += typeRevenue;
        }

        roomTypeMetrics.sort(Comparator.comparing(DashboardRoomTypeMetric::getRoomTypeName, String.CASE_INSENSITIVE_ORDER));

        double occupancyRate = totalRooms == 0 ? 0.0 : percentage(bookedRooms, totalRooms);
        double revPar = totalRooms == 0 ? 0.0 : totalRevenue / totalRooms;

        return new DashboardReport(
                reportDate,
                totalRooms,
                bookedRooms,
                occupancyRate,
                totalRevenue,
                revPar,
                roomTypeMetrics
        );
    }

    private boolean isActiveOnDate(BookingRecord booking, LocalDate reportDate) {
        return !reportDate.isBefore(booking.getCheckInDate())
                && reportDate.isBefore(booking.getCheckOutDate());
    }

    private double calculateDailyRevenue(RoomType roomType, int bookedRooms) {
        if (bookedRooms <= 0) {
            return 0.0;
        }
        double subtotal = roomType.getPrice() * bookedRooms;
        double taxRate = roomType.getPrice() >= 7500 ? 0.18 : 0.05;
        return subtotal + (subtotal * taxRate);
    }

    private double percentage(int part, int whole) {
        return (part * 100.0) / whole;
    }
}
