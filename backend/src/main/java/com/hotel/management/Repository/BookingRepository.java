package com.hotel.management.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.management.Entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerCustomerId(Long customerId);

    List<Booking> findByBookingStatus(String bookingStatus);
    boolean existsByRoomRoomIdAndBookingStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
        Long roomId, String status, LocalDate checkOut, LocalDate checkIn);
}