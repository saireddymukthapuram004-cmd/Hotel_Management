package com.hotel.management.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hotel.management.Entity.Payment;
import com.hotel.management.Repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment makePayment(Payment payment) {
        payment.setPaymentDate(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }
    public Payment confirm(Long id) {
    Payment p = paymentRepository.findById(id).orElseThrow(() ->
            new com.hotel.management.Exception.ResourceNotFoundException("Payment not found"));
    p.setPaymentStatus("PAID");
    p.setPaymentDate(LocalDateTime.now());
    return paymentRepository.save(p);
}
}