package com.hotel.management.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.management.DTO.BookingRequest;
import com.hotel.management.Entity.Booking;
import com.hotel.management.Entity.Customer;
import com.hotel.management.Entity.Payment;
import com.hotel.management.Entity.Room;
import com.hotel.management.Entity.RoomType;
import com.hotel.management.Exception.BookingException;
import com.hotel.management.Exception.ResourceNotFoundException;
import com.hotel.management.Repository.BookingRepository;
import com.hotel.management.Repository.CustomerRepository;
import com.hotel.management.Repository.PaymentRepository;
import com.hotel.management.Repository.RoomRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final RoomRepository rooms;
    private final PaymentRepository payments;

    public BookingService(BookingRepository bookings, CustomerRepository customers,
                          RoomRepository rooms, PaymentRepository payments) {
        this.bookings = bookings;
        this.customers = customers;
        this.rooms = rooms;
        this.payments = payments;
    }

    public Map<String, Object> availability(String type, LocalDate checkIn, int days) {
        RoomType roomType = RoomType.from(type);
        List<Room> all = rooms.findByRoomTypeIgnoreCase(type);
        return Map.of(
                "total", all.size(),
                "available", free(all, checkIn, days).size(),
                "capacity", roomType.capacity,
                "price", roomType.price);
    }

    private List<Room> free(List<Room> all, LocalDate checkIn, int days) {
        return all.stream()
                .filter(r -> !"MAINTENANCE".equals(r.getStatus()))
                .filter(r -> !bookings
                        .existsByRoomRoomIdAndBookingStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                                r.getRoomId(), "CANCELLED", checkIn.plusDays(days), checkIn))
                .toList();
    }

    // one booking and one payment per room
    @Transactional
public Map<String, Object> createBooking(BookingRequest req) {
    if (blank(req.getCustomerName()) || blank(req.getEmail()) || blank(req.getMobileNumber())
            || req.getCheckInDate() == null || req.getCheckInDate().isBefore(LocalDate.now())
            || req.getDays() == null || req.getDays() < 1
            || req.getRoomQuantity() == null || req.getRoomQuantity() < 1
            || req.getNumberOfPersons() == null || req.getNumberOfPersons() < 1
            || req.getPaymentMode() == null
            || !List.of("CARD", "CASH", "UPI").contains(req.getPaymentMode())) {
        throw new BookingException("Check the booking details");
    }

    RoomType type = RoomType.from(req.getRoomType());
    if (req.getNumberOfPersons() > type.capacity * req.getRoomQuantity()) {
        throw new BookingException("Too many persons for the selected rooms");
    }

    List<Room> available = free(rooms.findWithLockByRoomTypeIgnoreCase(type.name()),
            req.getCheckInDate(), req.getDays());
    if (available.size() < req.getRoomQuantity()) {
        throw new BookingException("Only " + available.size() + " rooms available");
    }

    Customer customer = customers.findFirstByEmailIgnoreCase(req.getEmail()).orElseGet(() -> {
        Customer c = new Customer();
        c.setCustomerName(req.getCustomerName());
        c.setEmail(req.getEmail());
        c.setMobileNumber(req.getMobileNumber());
        c.setCreatedAt(LocalDateTime.now());
        return customers.save(c);
    });

    String status = !"CASH".equals(req.getPaymentMode()) && !blank(req.getTransactionId())
            ? "PAID" : "PENDING";
    BigDecimal amount = BigDecimal.valueOf((long) type.price * req.getDays());
    int personsLeft = req.getNumberOfPersons();

    for (Room room : available.subList(0, req.getRoomQuantity())) {
        int guests = Math.min(personsLeft, type.capacity);
        personsLeft -= guests;

        Booking b = new Booking();
        b.setCustomer(customer);
        b.setRoom(room);
        b.setCheckInDate(req.getCheckInDate());
        b.setCheckOutDate(req.getCheckInDate().plusDays(req.getDays()));
        b.setCheckInTime(java.time.LocalTime.of(12, 0));
b.setCheckOutTime(java.time.LocalTime.of(11, 0));
        b.setNumberOfStays(req.getDays());
        b.setNumberOfPersons(guests);
        b.setRoomQuantity(1);
        b.setTotalAmount(amount);
        b.setBookingStatus("CONFIRMED");
        b.setBookedAt(LocalDateTime.now());
        bookings.save(b);

        Payment p = new Payment();
        p.setBooking(b);
        p.setAmount(amount);
        p.setPaymentMode(req.getPaymentMode());
        p.setTransactionId(req.getTransactionId());
        p.setPaymentStatus(status);
        p.setPaymentDate(LocalDateTime.now());
        payments.save(p);
    }
    return Map.of("paymentStatus", status,
            "amount", amount.multiply(BigDecimal.valueOf(req.getRoomQuantity())));
}

private boolean blank(String s) {
    return s == null || s.isBlank();
}
    public List<Booking> getAllBookings() {
        return bookings.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookings.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    public String cancelBooking(Long id) {
        Booking b = getBookingById(id);
        b.setBookingStatus("CANCELLED");
        bookings.save(b);
        return "Booking cancelled successfully";
    }
    public List<Map<String, Object>> customerDetails(Long customerId) {
    return bookings.findByCustomerCustomerId(customerId).stream().map(b -> {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bookingId", b.getBookingId());
        m.put("roomType", b.getRoom().getRoomType());
        m.put("roomNumber", b.getRoom().getRoomNumber());
        m.put("checkInDate", b.getCheckInDate());
        m.put("checkInTime", b.getCheckInTime());
        m.put("checkOutDate", b.getCheckOutDate());
        m.put("checkOutTime", b.getCheckOutTime());
        m.put("amount", b.getTotalAmount());
        m.put("status", b.getBookingStatus());
        payments.findByBookingBookingId(b.getBookingId()).stream().findFirst().ifPresent(p -> {
            m.put("paymentMode", p.getPaymentMode());
            m.put("paymentStatus", p.getPaymentStatus());
        });
        return m;
    }).toList();
}

public String checkOut(Long id) {
    Booking b = getBookingById(id);
    if (!"CONFIRMED".equals(b.getBookingStatus()) || b.getCheckInDate().isAfter(LocalDate.now())) {
        throw new BookingException("This booking cannot be checked out");
    }
    b.setCheckOutDate(LocalDate.now());
    b.setCheckOutTime(java.time.LocalTime.now().withNano(0));
    b.setBookingStatus("CHECKED_OUT");
    bookings.save(b);
    return "Checked out successfully";
}
}