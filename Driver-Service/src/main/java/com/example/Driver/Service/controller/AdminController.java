package com.example.Driver.Service.controller;
import com.example.Driver.Service.dto.DriverResponseDTO;
import com.example.Driver.Service.service.DriverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Slf4j
@RestController
@RequestMapping("/admin/drivers")
@RequiredArgsConstructor
public class AdminController {
    private final DriverService driverService;


    @PatchMapping("/{id}/verify")
    public ResponseEntity<Map<String, String>> verifyDriver(
            @PathVariable Long id,
            @RequestParam Boolean isVerified) {

        log.info("Admin changing verification status for driver ID: {} to {}", id, isVerified);

        driverService.verifyDriver(id, isVerified);

        Map<String, String> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", isVerified ? "Driver verified by Admin successfully!" : "Driver unverified by Admin.");

        return ResponseEntity.ok(response);
    }
    @GetMapping("/all")
    public ResponseEntity<List<DriverResponseDTO>> getAllDrivers() {
        log.info("Admin requested the list of all registered drivers");

        List<DriverResponseDTO> allDrivers = driverService.getAllDrivers();

        return ResponseEntity.ok(allDrivers);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDriver(@PathVariable Long id) {
        log.info("Admin initiated delete request for driver ID: {}", id);

        driverService.deleteDriverById(id);


        Map<String, String> response = new HashMap<>();
        response.put("status", "DELETED");
        response.put("message", "Driver and their vehicle records have been permanently removed.");

        return ResponseEntity.ok(response);
    }
}
