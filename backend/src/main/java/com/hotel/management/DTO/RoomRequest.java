package com.hotel.management.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RoomRequest {

    private String roomNumber;
    private String roomType;
    private BigDecimal pricePerNight;
    private Integer capacity;
    private String status;
    private String description;
}
