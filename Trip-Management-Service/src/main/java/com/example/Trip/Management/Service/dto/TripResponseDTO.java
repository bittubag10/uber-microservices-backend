package com.example.Trip.Management.Service.dto;

import com.example.Trip.Management.Service.enums.TripStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TripResponseDTO {
    private Long id;
    private Long riderId;
    private Long driverId;
    private String pickupLocation;
    private String dropLocation;
    private Double fare;
    private String otp;
    private TripStatus tripStatus;
    private LocalDateTime requestedAt;
}
