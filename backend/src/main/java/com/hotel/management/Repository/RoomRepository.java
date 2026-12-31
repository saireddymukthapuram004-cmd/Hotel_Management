package com.hotel.management.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.hotel.management.Entity.Room;

import jakarta.persistence.LockModeType;

public interface RoomRepository extends JpaRepository<com.hotel.management.Entity.Room, Long> {
    List<Room> findByRoomTypeIgnoreCase(String roomType);

    // locks rooms while booking, to prevent double booking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Room> findWithLockByRoomTypeIgnoreCase(String roomType);
}
