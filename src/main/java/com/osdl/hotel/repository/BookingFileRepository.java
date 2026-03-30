package com.osdl.hotel.repository;

import com.osdl.hotel.model.BookingRecord;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingFileRepository {

    private static final String DELIMITER = "\t";
    private final Path filePath;

    public BookingFileRepository(Path filePath) {
        this.filePath = filePath;
    }

    public List<BookingRecord> readAll() {
        initializeStorage();

        try {
            List<String> lines = Files.readAllLines(filePath);
            List<BookingRecord> bookingRecords = new ArrayList<>();

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                bookingRecords.add(fromLine(line));
            }
            return bookingRecords;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read booking data from file.", exception);
        }
    }

    public void appendAll(List<BookingRecord> bookingRecords) {
        if (bookingRecords == null || bookingRecords.isEmpty()) {
            return;
        }

        initializeStorage();

        List<String> lines = bookingRecords.stream()
                .map(this::toLine)
                .toList();

        try {
            Files.write(
                    filePath,
                    lines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write booking data to file.", exception);
        }
    }

    public void writeAll(List<BookingRecord> bookingRecords) {
        initializeStorage();

        List<String> lines = (bookingRecords == null ? List.<BookingRecord>of() : bookingRecords).stream()
                .map(this::toLine)
                .toList();

        try {
            Files.write(
                    filePath,
                    lines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to overwrite booking data file.", exception);
        }
    }

    private void initializeStorage() {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to initialize booking storage file.", exception);
        }
    }

    private String toLine(BookingRecord bookingRecord) {
        return escape(bookingRecord.getBookingId()) + DELIMITER
            + escape(bookingRecord.getRoomTypeName()) + DELIMITER
                + bookingRecord.getCheckInDate() + DELIMITER
                + bookingRecord.getCheckOutDate() + DELIMITER
                + bookingRecord.getQuantity() + DELIMITER
                + escape(bookingRecord.getCustomerName()) + DELIMITER
                + escape(bookingRecord.getPhoneNumber()) + DELIMITER
                + escape(bookingRecord.getEmailId());
    }

    private BookingRecord fromLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 7 && parts.length != 8) {
            throw new IllegalStateException("Corrupt booking record found in file.");
        }

        if (parts.length == 8) {
            return new BookingRecord(
                unescape(parts[0]),
                unescape(parts[1]),
                LocalDate.parse(parts[2]),
                LocalDate.parse(parts[3]),
                Integer.parseInt(parts[4]),
                unescape(parts[5]),
                unescape(parts[6]),
                unescape(parts[7])
            );
        }

        String roomTypeName = unescape(parts[0]);
        LocalDate checkInDate = LocalDate.parse(parts[1]);
        LocalDate checkOutDate = LocalDate.parse(parts[2]);
        int quantity = Integer.parseInt(parts[3]);
        String customerName = unescape(parts[4]);
        String phoneNumber = unescape(parts[5]);
        String emailId = unescape(parts[6]);

        String generatedBookingId = roomTypeName + "|" + checkInDate + "|" + checkOutDate + "|"
            + quantity + "|" + phoneNumber + "|" + customerName;

        return new BookingRecord(
            generatedBookingId,
            roomTypeName,
            checkInDate,
            checkOutDate,
            quantity,
            customerName,
            phoneNumber,
            emailId
        );
    }

    private String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String unescape(String value) {
        StringBuilder builder = new StringBuilder();
        boolean escaped = false;

        for (char character : value.toCharArray()) {
            if (escaped) {
                switch (character) {
                    case 't' -> builder.append('\t');
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case '\\' -> builder.append('\\');
                    default -> {
                        builder.append('\\');
                        builder.append(character);
                    }
                }
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else {
                builder.append(character);
            }
        }

        if (escaped) {
            builder.append('\\');
        }

        return builder.toString();
    }
}
