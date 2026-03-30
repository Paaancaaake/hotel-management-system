package com.osdl.hotel.repository;

import com.osdl.hotel.model.RoomOccupancyRecord;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class RoomOccupancyFileRepository {

    private static final String DELIMITER = "\t";
    private final Path filePath;

    public RoomOccupancyFileRepository(Path filePath) {
        this.filePath = filePath;
    }

    public List<RoomOccupancyRecord> readAll() {
        initializeStorage();

        try {
            List<String> lines = Files.readAllLines(filePath);
            List<RoomOccupancyRecord> records = new ArrayList<>();

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                records.add(fromLine(line));
            }
            return records;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read room occupancy data from file.", exception);
        }
    }

    public void writeAll(List<RoomOccupancyRecord> records) {
        initializeStorage();

        List<String> lines = (records == null ? List.<RoomOccupancyRecord>of() : records).stream()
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
            throw new IllegalStateException("Failed to write room occupancy data to file.", exception);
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
            throw new IllegalStateException("Failed to initialize room occupancy storage file.", exception);
        }
    }

    private String toLine(RoomOccupancyRecord record) {
        return escape(record.getBookingId()) + DELIMITER
                + escape(record.getRoomTypeName()) + DELIMITER
                + record.getRoomNumber() + DELIMITER
                + record.isOccupied();
    }

    private RoomOccupancyRecord fromLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 4) {
            throw new IllegalStateException("Corrupt room occupancy record found in file.");
        }

        return new RoomOccupancyRecord(
                unescape(parts[0]),
                unescape(parts[1]),
                Integer.parseInt(parts[2]),
                Boolean.parseBoolean(parts[3])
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
