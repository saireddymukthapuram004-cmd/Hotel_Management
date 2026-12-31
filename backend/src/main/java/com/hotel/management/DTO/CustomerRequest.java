package com.hotel.management.DTO;


import lombok.Data;

@Data
public class CustomerRequest {

    private String customerName;
    private Integer age;
    private String gender;
    private String mobileNumber;
    private String email;
    private Integer numberOfPersons;
}
