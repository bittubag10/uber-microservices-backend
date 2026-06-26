package com.example.Rider.Service.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiderResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private AddressDTO address;
}
