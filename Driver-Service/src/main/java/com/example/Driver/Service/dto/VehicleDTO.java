package com.example.Driver.Service.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {

    private String vehicleNumber;
    private String model;
    private String color;
    private String type;
}
