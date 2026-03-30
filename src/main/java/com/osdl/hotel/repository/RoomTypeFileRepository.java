package com.osdl.hotel.repository;

import com.osdl.hotel.model.RoomType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class RoomTypeFileRepository {

    private static final String DELIMITER = "\t";
    private final Path filePath;

    public RoomTypeFileRepository(Path filePath) {
        this.filePath = filePath;
    }

    public List<RoomType> readAll() {
        initializeStorage();

        try {
            List<String> lines = Files.readAllLines(filePath);
            List<RoomType> roomTypes = new ArrayList<>();

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                roomTypes.add(fromLine(line));
            }
            return roomTypes;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read room type data from file.", exception);
        }
    }

    public void writeAll(List<RoomType> roomTypes) {
        initializeStorage();

        List<String> lines = roomTypes.stream()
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
            throw new IllegalStateException("Failed to write room type data to file.", exception);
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
            throw new IllegalStateException("Failed to initialize room type storage file.", exception);
        }
    }

    private String toLine(RoomType roomType) {
        return escape(roomType.getTypeName()) + DELIMITER
                + escape(roomType.getDescription()) + DELIMITER
                + roomType.getNumberOfAdults() + DELIMITER
                + roomType.getPrice() + DELIMITER
                + roomType.getTotalQuantity();
    }

    private RoomType fromLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 5) {
            throw new IllegalStateException("Corrupt room type record found in file.");
        }

        String typeName = unescape(parts[0]);
        String description = unescape(parts[1]);
        int adults = Integer.parseInt(parts[2]);
        double price = Double.parseDouble(parts[3]);
        int totalQuantity = Integer.parseInt(parts[4]);

        return new RoomType(typeName, description, adults, price, totalQuantity);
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
