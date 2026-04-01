package com.osdl.hotel.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.osdl.hotel.model.BookingGroup;
import com.osdl.hotel.model.BookingItem;
import com.osdl.hotel.model.BookingItems;
import com.osdl.hotel.model.BookingRecord;
import com.osdl.hotel.model.ModificationSettlement;
import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.repository.BookingFileRepository;
import com.osdl.hotel.repository.RoomOccupancyFileRepository;

public class BookingService {

    private final InventoryService inventoryService;
    private final BookingFileRepository bookingFileRepository;
    private final RoomOccupancyFileRepository roomOccupancyFileRepository;
    private BookingRecord pendingModificationRecord;
    private String pendingModificationBookingId;
    private String pendingModificationCustomerName;
    private String pendingModificationPhoneNumber;
    private String pendingModificationEmailId;
    private double pendingModificationOldBillAmount;

    public BookingService(
            InventoryService inventoryService,
            BookingFileRepository bookingFileRepository,
            RoomOccupancyFileRepository roomOccupancyFileRepository
    ) {
        this.inventoryService = inventoryService;
        this.bookingFileRepository = bookingFileRepository;
        this.roomOccupancyFileRepository = roomOccupancyFileRepository;
    }

    public List<RoomType> searchAvailableRoomTypes(LocalDate checkInDate, LocalDate checkOutDate) {
        List<RoomType> availableRoomTypes = new ArrayList<>();
        List<BookingRecord> bookingRecords = new ArrayList<>(bookingFileRepository.readAll());

        if (pendingModificationRecord != null) {
            bookingRecords.removeIf(record -> record.getBookingId().equals(pendingModificationBookingId));
        }

        for (RoomType roomType : inventoryService.getAllRoomTypes()) {
            int bookedQuantity = getBookedQuantity(roomType.getTypeName(), checkInDate, checkOutDate, bookingRecords);
            int availableQuantity = roomType.getTotalQuantity() - bookedQuantity;
            if (availableQuantity > 0) {
                availableRoomTypes.add(new RoomType(
                        roomType.getTypeName(),
                        roomType.getDescription(),
                        roomType.getNumberOfAdults(),
                        roomType.getPrice(),
                        availableQuantity
                ));
            }
        }

        return availableRoomTypes;
    }

    public void confirmBooking(BookingItems bookingItems, String customerName, String phoneNumber, String emailId) {
        if (bookingItems == null || bookingItems.isEmpty()) {
            throw new IllegalArgumentException("No booking items selected.");
        }

        String finalCustomerName = customerName;
        String finalPhoneNumber = phoneNumber;
        String finalEmailId = emailId;

        if (pendingModificationRecord != null) {
            finalCustomerName = pendingModificationCustomerName;
            finalPhoneNumber = pendingModificationPhoneNumber;
            finalEmailId = pendingModificationEmailId;
        }

        List<BookingRecord> existingRecords = new ArrayList<>(bookingFileRepository.readAll());

        String bookingIdForNewRecords = java.util.UUID.randomUUID().toString();

        if (pendingModificationRecord != null) {
            bookingIdForNewRecords = pendingModificationBookingId;
            boolean removedOldBooking = existingRecords.removeIf(
                    record -> record.getBookingId().equals(pendingModificationBookingId)
            );
            if (!removedOldBooking) {
                throw new IllegalStateException("Old booking not found. Modification cannot be completed.");
            }
        }

        for (BookingItem item : bookingItems.getItems()) {
            int bookedQuantity = getBookedQuantity(
                    item.getRoomType().getTypeName(),
                    item.getCheckInDate(),
                    item.getCheckOutDate(),
                    existingRecords
            );

            int configuredTotalQuantity = inventoryService.getAllRoomTypes().stream()
                .filter(roomType -> roomType.getTypeName().equals(item.getRoomType().getTypeName()))
                .mapToInt(RoomType::getTotalQuantity)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                    "Room type not found for booking: " + item.getRoomType().getTypeName()
                ));

            int currentlyAvailable = configuredTotalQuantity - bookedQuantity;
            if (item.getQuantity() > currentlyAvailable) {
                throw new IllegalStateException(
                        "Insufficient availability for room type "
                                + item.getRoomType().getTypeName()
                                + ". Available: " + currentlyAvailable
                                + ", selected: " + item.getQuantity() + "."
                );
            }
        }

        List<BookingRecord> newRecords = new ArrayList<>();
        for (BookingItem item : bookingItems.getItems()) {
            newRecords.add(new BookingRecord(
                    bookingIdForNewRecords,
                    item.getRoomType().getTypeName(),
                    item.getCheckInDate(),
                    item.getCheckOutDate(),
                    item.getQuantity(),
                    finalCustomerName,
                    finalPhoneNumber,
                    finalEmailId
            ));
        }

        existingRecords.addAll(newRecords);
        bookingFileRepository.writeAll(existingRecords);

        clearPendingModificationState();
    }

    public void cancelPendingModification() {
        clearPendingModificationState();
    }

    public List<BookingGroup> getBookingsByPhone(String phoneNumber) {
        String normalizedPhone = phoneNumber == null ? "" : phoneNumber.trim();

        List<BookingRecord> filteredRecords = bookingFileRepository.readAll().stream()
                .filter(record -> normalizedPhone.equals(record.getPhoneNumber()))
                .toList();

        Map<String, List<BookingRecord>> groupedByBookingId = filteredRecords.stream()
                .collect(Collectors.groupingBy(
                        BookingRecord::getBookingId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<BookingGroup> groups = new ArrayList<>();
        for (Map.Entry<String, List<BookingRecord>> entry : groupedByBookingId.entrySet()) {
            List<BookingRecord> records = entry.getValue();
            BookingRecord first = records.get(0);

            int totalRooms = records.stream().mapToInt(BookingRecord::getQuantity).sum();
            double totalAmount = records.stream().mapToDouble(this::calculateBookingTotal).sum();
            String roomSummary = records.stream()
                    .map(record -> record.getRoomTypeName() + " x" + record.getQuantity())
                    .collect(Collectors.joining(", "));

            groups.add(new BookingGroup(
                    first.getBookingId(),
                    first.getCustomerName(),
                    first.getPhoneNumber(),
                    first.getEmailId(),
                    first.getCheckInDate(),
                    first.getCheckOutDate(),
                    roomSummary,
                    totalRooms,
                    totalAmount
            ));
        }

        return groups;
    }

    public List<BookingRecord> getBookingRecordsByBookingId(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return List.of();
        }

        return bookingFileRepository.readAll().stream()
                .filter(record -> bookingId.equals(record.getBookingId()))
                .toList();
    }

    public void cancelBooking(BookingGroup bookingGroup) {
        if (bookingGroup == null) {
            throw new IllegalArgumentException("No booking selected.");
        }

        validateCanCancel(bookingGroup);

        List<BookingRecord> existingRecords = new ArrayList<>(bookingFileRepository.readAll());
        boolean removed = existingRecords.removeIf(record -> record.getBookingId().equals(bookingGroup.getBookingId()));
        if (!removed) {
            throw new IllegalStateException("Selected booking was not found.");
        }
        bookingFileRepository.writeAll(existingRecords);

        if (pendingModificationBookingId != null && pendingModificationBookingId.equals(bookingGroup.getBookingId())) {
            pendingModificationRecord = null;
            pendingModificationBookingId = null;
            pendingModificationCustomerName = null;
            pendingModificationPhoneNumber = null;
            pendingModificationEmailId = null;
            pendingModificationOldBillAmount = 0.0;
        }
    }

    public void startModification(BookingGroup bookingGroup) {
        if (bookingGroup == null) {
            throw new IllegalArgumentException("No booking selected.");
        }

        validateCanModify(bookingGroup);

        List<BookingRecord> bookingRecords = bookingFileRepository.readAll().stream()
                .filter(record -> record.getBookingId().equals(bookingGroup.getBookingId()))
                .toList();
        if (bookingRecords.isEmpty()) {
            throw new IllegalStateException("Selected booking was not found.");
        }

        pendingModificationRecord = bookingRecords.get(0);
        pendingModificationBookingId = bookingGroup.getBookingId();
        pendingModificationCustomerName = bookingGroup.getCustomerName();
        pendingModificationPhoneNumber = bookingGroup.getPhoneNumber();
        pendingModificationEmailId = bookingGroup.getEmailId();
        pendingModificationOldBillAmount = bookingRecords.stream().mapToDouble(this::calculateBookingTotal).sum();
    }

    public boolean isModificationInProgress() {
        return pendingModificationRecord != null;
    }

    private void clearPendingModificationState() {
        pendingModificationRecord = null;
        pendingModificationBookingId = null;
        pendingModificationCustomerName = null;
        pendingModificationPhoneNumber = null;
        pendingModificationEmailId = null;
        pendingModificationOldBillAmount = 0.0;
    }

    public ModificationSettlement calculateSettlement(BookingItems bookingItems) {
        double newBillAmount = bookingItems == null ? 0.0 : bookingItems.getGrandTotal();

        if (!isModificationInProgress()) {
            return ModificationSettlement.regular(newBillAmount);
        }

        double modificationCharge = pendingModificationOldBillAmount * 0.20;
        double netPayable = newBillAmount + modificationCharge - pendingModificationOldBillAmount;

        return new ModificationSettlement(
                true,
                pendingModificationOldBillAmount,
                newBillAmount,
                modificationCharge,
                netPayable
        );
    }

    public double calculateCancellationRefund(BookingGroup bookingGroup) {
        if (bookingGroup == null) {
            throw new IllegalArgumentException("No booking selected.");
        }

        validateCanCancel(bookingGroup);

        long daysBeforeCheckIn = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), bookingGroup.getCheckInDate());
        double refundRate = daysBeforeCheckIn < 7 ? 0.50 : 0.75;
        return bookingGroup.getTotalAmount() * refundRate;
    }

    public double calculateBookingTotal(BookingRecord bookingRecord) {
        RoomType roomType = inventoryService.getAllRoomTypes().stream()
                .filter(item -> item.getTypeName().equals(bookingRecord.getRoomTypeName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Room type not found for booking: " + bookingRecord.getRoomTypeName()));

        long nights = java.time.temporal.ChronoUnit.DAYS.between(
                bookingRecord.getCheckInDate(),
                bookingRecord.getCheckOutDate()
        );
        double subtotal = roomType.getPrice() * bookingRecord.getQuantity() * nights;
        double taxRate = roomType.getPrice() >= 7500 ? 0.18 : 0.05;
        return subtotal + (subtotal * taxRate);
    }

    private int getBookedQuantity(
            String roomTypeName,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            List<BookingRecord> bookingRecords
    ) {
        return bookingRecords.stream()
                .filter(record -> roomTypeName.equals(record.getRoomTypeName()))
                .filter(record -> record.overlaps(checkInDate, checkOutDate))
                .mapToInt(BookingRecord::getQuantity)
                .sum();
    }

    private void validateCanCancel(BookingGroup bookingGroup) {
        if (hasGeneratedRooms(bookingGroup.getBookingId())) {
            throw new IllegalStateException("This booking cannot be cancelled because room numbers have already been generated or check-in has started.");
        }
        if (LocalDate.now().isAfter(bookingGroup.getCheckInDate())) {
            throw new IllegalStateException("This booking cannot be cancelled because check-in date has already passed.");
        }
    }

    private void validateCanModify(BookingGroup bookingGroup) {
        if (hasGeneratedRooms(bookingGroup.getBookingId())) {
            throw new IllegalStateException("This booking cannot be modified because room numbers have already been generated or check-in has started.");
        }
        if (LocalDate.now().isAfter(bookingGroup.getCheckInDate())) {
            throw new IllegalStateException("This booking cannot be modified because check-in date has already passed.");
        }
    }

    private boolean hasGeneratedRooms(String bookingId) {
        return roomOccupancyFileRepository.readAll().stream()
                .anyMatch(record -> bookingId.equals(record.getBookingId()));
    }
}
