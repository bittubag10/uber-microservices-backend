package com.example.Driver.Service.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String licenseNumber;
    private Boolean isOnline;
    private Boolean isVerified;

    // Nested DTOs
    private AddressDTO address;
    private VehicleDTO vehicle;
}
