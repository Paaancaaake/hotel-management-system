package com.osdl.hotel.service;

import com.osdl.hotel.model.BookingGroup;
import com.osdl.hotel.model.BookingRecord;
import com.osdl.hotel.model.RoomOccupancyRecord;
import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.repository.RoomOccupancyFileRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CheckInService {

    private final BookingService bookingService;
    private final InventoryService inventoryService;
    private final RoomOccupancyFileRepository roomOccupancyFileRepository;

    public CheckInService(
            BookingService bookingService,
            InventoryService inventoryService,
            RoomOccupancyFileRepository roomOccupancyFileRepository
    ) {
        this.bookingService = bookingService;
        this.inventoryService = inventoryService;
        this.roomOccupancyFileRepository = roomOccupancyFileRepository;
    }

    public List<BookingGroup> getBookingsByPhone(String phoneNumber) {
        return bookingService.getBookingsByPhone(phoneNumber);
    }

    public List<String> assignRoomsAndCheckIn(BookingGroup bookingGroup) {
        if (bookingGroup == null) {
            throw new IllegalArgumentException("No booking selected for check-in.");
        }

        if (!java.time.LocalDate.now().equals(bookingGroup.getCheckInDate())) {
            throw new IllegalStateException("Check-in is allowed only on the booking check-in date.");
        }

        List<BookingRecord> bookingRecords = bookingService.getBookingRecordsByBookingId(bookingGroup.getBookingId());
        if (bookingRecords.isEmpty()) {
            throw new IllegalStateException("Booking records not found for selected booking.");
        }

        List<RoomOccupancyRecord> existingOccupancies = new ArrayList<>(roomOccupancyFileRepository.readAll());
        boolean alreadyCheckedIn = existingOccupancies.stream()
                .anyMatch(record -> record.isOccupied() && bookingGroup.getBookingId().equals(record.getBookingId()));
        if (alreadyCheckedIn) {
            throw new IllegalStateException("This booking is already checked in.");
        }

        List<RoomOccupancyRecord> newOccupancies = new ArrayList<>();
        List<String> assignedRooms = new ArrayList<>();

        for (BookingRecord record : bookingRecords) {
            for (int i = 0; i < record.getQuantity(); i++) {
                int assignedRoomNumber = nextAvailableRoomNumber(record.getRoomTypeName(), existingOccupancies, newOccupancies);
                newOccupancies.add(new RoomOccupancyRecord(
                        bookingGroup.getBookingId(),
                        record.getRoomTypeName(),
                        assignedRoomNumber,
                        true
                ));
                assignedRooms.add(record.getRoomTypeName() + " - Room " + assignedRoomNumber);
            }
        }

        existingOccupancies.addAll(newOccupancies);
        roomOccupancyFileRepository.writeAll(existingOccupancies);

        return assignedRooms;
    }

    private int nextAvailableRoomNumber(
            String roomTypeName,
            List<RoomOccupancyRecord> existingOccupancies,
            List<RoomOccupancyRecord> newOccupancies
    ) {
        int baseNumber = baseRoomNumber(roomTypeName);

        Set<Integer> occupiedRooms = new HashSet<>();
        for (RoomOccupancyRecord record : existingOccupancies) {
            if (record.isOccupied() && record.getRoomTypeName().equalsIgnoreCase(roomTypeName)) {
                occupiedRooms.add(record.getRoomNumber());
            }
        }
        for (RoomOccupancyRecord record : newOccupancies) {
            if (record.isOccupied() && record.getRoomTypeName().equalsIgnoreCase(roomTypeName)) {
                occupiedRooms.add(record.getRoomNumber());
            }
        }

        int roomNumber = baseNumber + 1;
        while (occupiedRooms.contains(roomNumber)) {
            roomNumber++;
        }
        return roomNumber;
    }

    private int baseRoomNumber(String roomTypeName) {
        if (roomTypeName == null || roomTypeName.isBlank()) {
            throw new IllegalArgumentException("Room type name is required for room assignment.");
        }

        List<RoomType> configuredRoomTypes = inventoryService.getAllRoomTypes();
        for (int index = 0; index < configuredRoomTypes.size(); index++) {
            RoomType configured = configuredRoomTypes.get(index);
            if (roomTypeName.equalsIgnoreCase(configured.getTypeName())) {
                return (index + 1) * 100;
            }
        }

        throw new IllegalStateException("Room type '" + roomTypeName + "' is not configured in inventory.");
    }
}
