package com.example.Driver.Service.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverRegistrationDTO {
    private String name;
    private String email;
    private String phone;
    private String licenseNumber;

    // Nested DTOs
    private AddressDTO address;
    private VehicleDTO vehicle;
}
