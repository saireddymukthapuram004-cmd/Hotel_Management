package com.hotel.management.Repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.management.Entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingBookingId(Long bookingId);

    List<Payment> findByPaymentStatus(String paymentStatus);
}
