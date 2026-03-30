package com.osdl.hotel.service;

import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.repository.RoomTypeFileRepository;
import java.util.List;

public class InventoryService {

    private final RoomTypeFileRepository roomTypeFileRepository;

    public InventoryService(RoomTypeFileRepository roomTypeFileRepository) {
        this.roomTypeFileRepository = roomTypeFileRepository;
    }

    public List<RoomType> getAllRoomTypes() {
        return roomTypeFileRepository.readAll();
    }

    public void createRoomType(RoomType roomType) {
        validateRoomType(roomType);

        List<RoomType> roomTypes = roomTypeFileRepository.readAll();
        roomTypes.add(roomType);
        roomTypeFileRepository.writeAll(roomTypes);
    }

    public void updateRoomType(int index, RoomType updatedRoomType) {
        validateRoomType(updatedRoomType);

        List<RoomType> roomTypes = roomTypeFileRepository.readAll();
        if (index < 0 || index >= roomTypes.size()) {
            throw new IllegalArgumentException("Invalid room type index.");
        }

        roomTypes.set(index, updatedRoomType);
        roomTypeFileRepository.writeAll(roomTypes);
    }

    public void deleteRoomType(int index) {
        List<RoomType> roomTypes = roomTypeFileRepository.readAll();
        if (index < 0 || index >= roomTypes.size()) {
            throw new IllegalArgumentException("Invalid room type index.");
        }

        roomTypes.remove(index);
        roomTypeFileRepository.writeAll(roomTypes);
    }

    private void validateRoomType(RoomType roomType) {
        if (roomType.getTypeName() == null || roomType.getTypeName().isBlank()) {
            throw new IllegalArgumentException("Room type name is required.");
        }
        if (roomType.getDescription() == null || roomType.getDescription().isBlank()) {
            throw new IllegalArgumentException("Room type description is required.");
        }
        if (roomType.getNumberOfAdults() <= 0) {
            throw new IllegalArgumentException("Number of adults must be greater than 0.");
        }
        if (roomType.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be 0 or more.");
        }
        if (roomType.getTotalQuantity() < 0) {
            throw new IllegalArgumentException("Total quantity must be 0 or more.");
        }
    }
}
