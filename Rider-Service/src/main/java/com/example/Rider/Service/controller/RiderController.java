package com.example.Rider.Service.controller;

import com.example.Rider.Service.dto.RiderRegistrationDTO;
import com.example.Rider.Service.dto.RiderResponseDTO;
import com.example.Rider.Service.service.RiderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/rider")
@RequiredArgsConstructor
public class RiderController {
    private final RiderService riderService;

    @PostMapping
    public ResponseEntity<RiderResponseDTO> registerRider(@RequestBody RiderRegistrationDTO registrationDTO) {
        log.info("Attempting to register new rider: {}", registrationDTO);
        RiderResponseDTO savedRider = riderService.createNewRider(registrationDTO);
        return new ResponseEntity<>(savedRider, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<RiderResponseDTO> getRiderProfile(@PathVariable Long id) {
        log.info("Request to get profile for rider ID: {}", id);
        return ResponseEntity.ok(riderService.getRiderProfile(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RiderResponseDTO> updateRiderProfile(
            @PathVariable Long id,
            @RequestBody RiderRegistrationDTO updateDTO) {
        log.info("Request to update profile for rider ID: {}", id);
        return ResponseEntity.ok(riderService.updateRiderProfile(id, updateDTO));
    }
}
