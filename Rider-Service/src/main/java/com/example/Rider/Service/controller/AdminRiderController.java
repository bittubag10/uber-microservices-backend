package com.example.Rider.Service.controller;
import com.example.Rider.Service.dto.RiderResponseDTO;
import com.example.Rider.Service.service.RiderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/riders")
@RequiredArgsConstructor
public class AdminRiderController {

    private final RiderService riderService;

    @GetMapping("/all")
    public ResponseEntity<List<RiderResponseDTO>> getAllRiders() {
        log.info("Admin requested list of all riders");
        return ResponseEntity.ok(riderService.getAllRiders());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRider(@PathVariable Long id) {
        log.info("Admin requested deletion of rider ID: {}", id);
        riderService.deleteRider(id);

        Map<String, String> response = new HashMap<>();
        response.put("status", "DELETED");
        response.put("message", "Rider account permanently removed from the system.");
        return ResponseEntity.ok(response);
    }
}
