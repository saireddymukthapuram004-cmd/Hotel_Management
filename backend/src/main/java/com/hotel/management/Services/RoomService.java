package com.hotel.management.Services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.management.Entity.Room;
import com.hotel.management.Repository.RoomRepository;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Room addRoom(Room room) {
        applyType(room);
        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id).orElse(null);
    }

    public Room updateRoom(Long id, Room room) {

        Room existing = roomRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setRoomNumber(room.getRoomNumber());
            existing.setRoomType(room.getRoomType());
            existing.setPricePerNight(room.getPricePerNight());
            existing.setCapacity(room.getCapacity());
            existing.setStatus(room.getStatus());
            existing.setDescription(room.getDescription());

            return roomRepository.save(existing);
        }

        return null;
    }

    private void applyType(Room room) {
    var type = com.hotel.management.Entity.RoomType.from(room.getRoomType());
    room.setRoomType(type.name());
    room.setCapacity(type.capacity);
    room.setPricePerNight(java.math.BigDecimal.valueOf(type.price));
}

    public String deleteRoom(Long id) {

        Room room = roomRepository.findById(id).orElse(null);

        if (room != null) {
            roomRepository.delete(room);
            return "Room deleted successfully";
        }

        return "Room not found";
    }
}
