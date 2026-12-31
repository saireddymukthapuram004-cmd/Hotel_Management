package com.hotel.management.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.management.DTO.BookingRequest;
import com.hotel.management.Entity.Booking;
import com.hotel.management.Services.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Create Booking
    @PostMapping
public java.util.Map<String, Object> createBooking(@RequestBody BookingRequest request) {
    return bookingService.createBooking(request);
}

@GetMapping("/availability")
public java.util.Map<String, Object> availability(
        @RequestParam String roomType,
        @RequestParam @org.springframework.format.annotation.DateTimeFormat(
                iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
        java.time.LocalDate checkInDate,
        @RequestParam int days) {
    return bookingService.availability(roomType, checkInDate, days);
}

    // Get All Bookings
    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    // Get Booking By ID
    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    // Cancel Booking
    @PutMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }
    @GetMapping("/customer/{customerId}")
public List<java.util.Map<String, Object>> customerDetails(@PathVariable Long customerId) {
    return bookingService.customerDetails(customerId);
}

@PutMapping("/{id}/checkout")
public String checkOut(@PathVariable Long id) {
    return bookingService.checkOut(id);
}
}