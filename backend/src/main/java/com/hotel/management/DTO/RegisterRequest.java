package com.hotel.management.DTO;

import lombok.Data;

@Data
public class RegisterRequest {
    
    private String name;
    private String email;
    private String mobileNumber;
    private String password;

    private Integer age;
    private String gender;
    private Integer numberOfPersons;

}
