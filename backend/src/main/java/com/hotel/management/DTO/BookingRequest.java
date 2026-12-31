package com.hotel.management.DTO;

import java.time.LocalDate;

import lombok.Data;

@Data
public class BookingRequest {
    private String customerName, email, mobileNumber, roomType, paymentMode, transactionId;
    private Integer roomQuantity, days, numberOfPersons;
    private LocalDate checkInDate;
}