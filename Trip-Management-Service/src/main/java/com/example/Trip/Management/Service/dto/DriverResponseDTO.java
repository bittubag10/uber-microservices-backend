package com.example.Trip.Management.Service.dto;

import lombok.Data;

@Data
public class DriverResponseDTO {
    private Long id;
    private String name;
    private String phone;
    private Boolean isOnline;
    private Boolean isVerified;
}
