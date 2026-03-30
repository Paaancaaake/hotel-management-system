package com.osdl.hotel.service;

import com.osdl.hotel.model.BookingRecord;
import com.osdl.hotel.model.CheckOutPreview;
import com.osdl.hotel.model.RoomOccupancyRecord;
import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.repository.RoomOccupancyFileRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CheckOutService {

    private final BookingService bookingService;
    private final InventoryService inventoryService;
    private final RoomOccupancyFileRepository roomOccupancyFileRepository;

    public CheckOutService(
            BookingService bookingService,
            InventoryService inventoryService,
            RoomOccupancyFileRepository roomOccupancyFileRepository
    ) {
        this.bookingService = bookingService;
        this.inventoryService = inventoryService;
        this.roomOccupancyFileRepository = roomOccupancyFileRepository;
    }

    public CheckOutPreview getCheckOutPreview(int roomNumber) {
        RoomOccupancyRecord occupiedRoom = findOccupiedRoom(roomNumber);

        List<BookingRecord> bookingRecords = bookingService.getBookingRecordsByBookingId(occupiedRoom.getBookingId());
        if (bookingRecords.isEmpty()) {
            throw new IllegalStateException("Booking details not found for this occupied room.");
        }

        BookingRecord roomBooking = bookingRecords.stream()
                .filter(record -> occupiedRoom.getRoomTypeName().equalsIgnoreCase(record.getRoomTypeName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Matching booking details not found for the room type."));

        LocalDate today = LocalDate.now();
        if (!today.equals(roomBooking.getCheckOutDate())) {
            throw new IllegalStateException("Check-out is allowed only on the booking check-out date.");
        }

        double finalBillAmount = calculatePerRoomBillAmount(roomBooking);

        return new CheckOutPreview(
                roomNumber,
                roomBooking.getBookingId(),
                roomBooking.getCustomerName(),
                roomBooking.getPhoneNumber(),
                roomBooking.getRoomTypeName(),
                roomBooking.getCheckInDate(),
                roomBooking.getCheckOutDate(),
                finalBillAmount
        );
    }

    public void confirmCheckOut(int roomNumber) {
        // Re-validate date and booking state before final occupancy update.
        getCheckOutPreview(roomNumber);

        List<RoomOccupancyRecord> occupancyRecords = new ArrayList<>(roomOccupancyFileRepository.readAll());
        boolean updated = false;

        for (int index = 0; index < occupancyRecords.size(); index++) {
            RoomOccupancyRecord record = occupancyRecords.get(index);
            if (record.getRoomNumber() == roomNumber && record.isOccupied()) {
                occupancyRecords.set(index, new RoomOccupancyRecord(
                        record.getBookingId(),
                        record.getRoomTypeName(),
                        record.getRoomNumber(),
                        false
                ));
                updated = true;
                break;
            }
        }

        if (!updated) {
            throw new IllegalStateException("Room is already unoccupied or does not exist.");
        }

        roomOccupancyFileRepository.writeAll(occupancyRecords);
    }

    private RoomOccupancyRecord findOccupiedRoom(int roomNumber) {
        return roomOccupancyFileRepository.readAll().stream()
                .filter(record -> record.getRoomNumber() == roomNumber)
                .filter(RoomOccupancyRecord::isOccupied)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No occupied room found for room number " + roomNumber + "."));
    }

    private double calculatePerRoomBillAmount(BookingRecord roomBooking) {
        RoomType roomType = inventoryService.getAllRoomTypes().stream()
                .filter(item -> item.getTypeName().equals(roomBooking.getRoomTypeName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Room type not found: " + roomBooking.getRoomTypeName()));

        long nights = ChronoUnit.DAYS.between(roomBooking.getCheckInDate(), roomBooking.getCheckOutDate());
        double subtotal = roomType.getPrice() * nights;
        double taxRate = roomType.getPrice() >= 7500 ? 0.18 : 0.05;
        return subtotal + (subtotal * taxRate);
    }
}
