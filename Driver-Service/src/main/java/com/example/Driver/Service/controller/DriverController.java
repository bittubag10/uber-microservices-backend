package com.example.Driver.Service.controller;

import com.example.Driver.Service.dto.DriverRegistrationDTO;
import com.example.Driver.Service.dto.DriverResponseDTO;
import com.example.Driver.Service.service.DriverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;


    @PostMapping
    public ResponseEntity<DriverResponseDTO> addDriver(@RequestBody DriverRegistrationDTO driverRegistrationDTO) {
        log.info("Attempting to register new driver: {}", driverRegistrationDTO);

        DriverResponseDTO savedDriverDto = driverService.createNewDriver(driverRegistrationDTO);

        return new ResponseEntity<>(savedDriverDto, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<DriverResponseDTO>getProfileByDriver(@PathVariable Long id){

        DriverResponseDTO driver = driverService.getProfileByDriver(id);

        return ResponseEntity.ok(driver);
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> toggleDriverStatus(
            @PathVariable Long id,
            @RequestParam Boolean isOnline) {

        log.info("Driver requesting status change for ID: {} to online={}", id, isOnline);

        // Service layer internally check karegi ki admin ne verify kiya hai ya nahi
        driverService.updateStatus(id, isOnline);

        Map<String, String> response = new HashMap<>();
        response.put("status", isOnline ? "Active" : "Offline");
        response.put("message", isOnline ? "You are now Online and ready for trips." : "You are now Offline.");

        return ResponseEntity.ok(response);
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<DriverResponseDTO> updateDriverProfile(
            @PathVariable Long id,
            @RequestBody DriverRegistrationDTO updateDTO) {

        log.info("Request received to update profile for driver ID: {}", id);

        DriverResponseDTO updatedDriver = driverService.updateDriverProfile(id, updateDTO);

        return ResponseEntity.ok(updatedDriver);
    }
}