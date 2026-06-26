package com.example.Trip.Management.Service.dto;

import lombok.Data;

@Data
public class TripRequestDTO {
    private Long riderId;
    private String pickupLocation;
    private String dropLocation;
}
