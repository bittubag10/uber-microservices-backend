package com.example.Driver.Service.service;

import com.example.Driver.Service.dto.DriverRegistrationDTO;
import com.example.Driver.Service.dto.DriverResponseDTO;

import java.util.List;

public interface DriverService {

    DriverResponseDTO createNewDriver(DriverRegistrationDTO driverRegistrationDTO);

    DriverResponseDTO getProfileByDriver(Long id);

    void verifyDriver(Long id, Boolean isVerified);

    void updateStatus(Long id, Boolean isOnline);

    List<DriverResponseDTO> getAllDrivers();

    void deleteDriverById(Long id);

    DriverResponseDTO updateDriverProfile(Long id, DriverRegistrationDTO updateDTO);
}
