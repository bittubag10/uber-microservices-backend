package com.example.Trip.Management.Service.controller;

import com.example.Trip.Management.Service.dto.TripResponseDTO;
import com.example.Trip.Management.Service.service.TripService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/trips")
@RequiredArgsConstructor
public class AdminTripController {

    private final TripService tripService;

    @GetMapping("/active")
    @RateLimiter(name = "adminActiveTripsLimit", fallbackMethod = "adminRateLimiterFallback")
    public ResponseEntity<List<TripResponseDTO>> getAllActiveTrips() {
        log.info("Admin requested list of all live active trips");
        return ResponseEntity.ok(tripService.getAllActiveTrips());
    }

    @GetMapping("/history/driver/{driverId}")
    public ResponseEntity<List<TripResponseDTO>> getDriverHistory(@PathVariable Long driverId) {
        log.info("Admin requested trip history for Driver ID: {}", driverId);
        return ResponseEntity.ok(tripService.getDriverTripHistory(driverId));
    }

    @GetMapping("/history/rider/{riderId}")
    public ResponseEntity<List<TripResponseDTO>> getRiderHistory(@PathVariable Long riderId) {
        log.info("Admin requested trip history for Rider ID: {}", riderId);
        return ResponseEntity.ok(tripService.getRiderTripHistory(riderId));
    }

    @PatchMapping("/{tripId}/cancel")
    public ResponseEntity<Map<String, String>> forceCancelTrip(@PathVariable Long tripId) {
        log.info("Admin force-cancelling Trip ID: {}", tripId);

        tripService.forceCancelTrip(tripId);

        Map<String, String> response = new HashMap<>();
        response.put("status", "CANCELLED");
        response.put("message", "Trip has been force-cancelled by Admin successfully. Driver is released.");

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<List<TripResponseDTO>> adminRateLimiterFallback(Throwable throwable) {
        log.warn("Admin dashboard active trips endpoint rate limit exceeded!");
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}