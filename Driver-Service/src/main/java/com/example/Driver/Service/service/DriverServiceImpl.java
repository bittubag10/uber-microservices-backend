package com.example.Driver.Service.service;

import com.example.Driver.Service.dto.DriverRegistrationDTO;
import com.example.Driver.Service.dto.DriverResponseDTO;
import com.example.Driver.Service.entity.Address;
import com.example.Driver.Service.entity.Driver;
import com.example.Driver.Service.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final ModelMapper modelMapper;

    @Override
    public DriverResponseDTO createNewDriver(DriverRegistrationDTO driverRegistrationDTO) {
        log.info("Creating a new driver: {}", driverRegistrationDTO);


        Driver driver = modelMapper.map(driverRegistrationDTO, Driver.class);


        driver.setIsOnline(false);
        driver.setIsVerified(false);


        Driver savedDriver = driverRepository.save(driver);
        log.info("Driver successfully saved with ID: {}", savedDriver.getId());


        return modelMapper.map(savedDriver, DriverResponseDTO.class);
    }

    @Override
    public DriverResponseDTO getProfileByDriver(Long id) {
        log.info("Fetching driver from database for ID: {}", id);

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));

        return modelMapper.map(driver, DriverResponseDTO.class);
    }


    @Override
    public void verifyDriver(Long id, Boolean isVerified) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));

        driver.setIsVerified(isVerified);
        driverRepository.save(driver);
        log.info("Driver ID {} verification status updated to {}", id, isVerified);
    }

    @Override
    public void updateStatus(Long id, Boolean isOnline) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));


        if (isOnline && !driver.getIsVerified()) {
            throw new RuntimeException("Access Denied: Admin has not verified your account yet!");
        }

        driver.setIsOnline(isOnline);
        driverRepository.save(driver);
        log.info("Driver ID {} changed their active status to online={}", id, isOnline);
    }

    @Override
    public List<DriverResponseDTO> getAllDrivers() {
        log.info("Fetching all registered drivers from database for Admin dashboard");


        List<Driver> drivers = driverRepository.findAll();


        return drivers.stream()
                .map(driver -> modelMapper.map(driver, DriverResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteDriverById(Long id) {
        log.info("Admin requesting deletion of driver with ID: {}", id);


        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));

        driverRepository.delete(driver);

        log.info("Driver with ID: {} and their vehicle successfully deleted by Admin", id);
    }

    @Override
    public DriverResponseDTO updateDriverProfile(Long id, DriverRegistrationDTO updateDTO) {
        log.info("Updating profile for driver ID: {}", id);


        Driver existingDriver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));


        existingDriver.setName(updateDTO.getName());
        existingDriver.setEmail(updateDTO.getEmail());
        existingDriver.setPhone(updateDTO.getPhone());
        existingDriver.setLicenseNumber(updateDTO.getLicenseNumber());


        if (updateDTO.getAddress() != null) {
            if (existingDriver.getAddress() == null) {
                existingDriver.setAddress(new Address());
            }
            existingDriver.getAddress().setStreet(updateDTO.getAddress().getStreet());
            existingDriver.getAddress().setCity(updateDTO.getAddress().getCity());
            existingDriver.getAddress().setState(updateDTO.getAddress().getState());
            existingDriver.getAddress().setPinCode(updateDTO.getAddress().getPinCode()); // FIX: pinCode C capital
        }

        if (updateDTO.getVehicle() != null && existingDriver.getVehicle() != null) {
            existingDriver.getVehicle().setVehicleNumber(updateDTO.getVehicle().getVehicleNumber());
            existingDriver.getVehicle().setModel(updateDTO.getVehicle().getModel());
            existingDriver.getVehicle().setColor(updateDTO.getVehicle().getColor()); // FIX: getColor() not getColors()
            existingDriver.getVehicle().setType(updateDTO.getVehicle().getType());
        }

        Driver updatedDriver = driverRepository.save(existingDriver);
        log.info("Driver profile updated successfully for ID: {}", id);

        return modelMapper.map(updatedDriver, DriverResponseDTO.class);
    }
}