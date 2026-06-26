package com.example.Trip.Management.Service.controller;

import com.example.Trip.Management.Service.dto.TripRequestDTO;
import com.example.Trip.Management.Service.dto.TripResponseDTO;
import com.example.Trip.Management.Service.service.TripService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping("/request")
    @RateLimiter(name = "riderRideRequestLimit", fallbackMethod = "rateLimiterFallback")
    public ResponseEntity<TripResponseDTO> requestRide(@RequestBody TripRequestDTO tripRequestDTO) {
        log.info("Received request to book a ride: {}", tripRequestDTO);
        TripResponseDTO tripResponse = tripService.requestNewTrip(tripRequestDTO);
        return new ResponseEntity<>(tripResponse, HttpStatus.CREATED);
    }

    @PatchMapping("/{tripId}/accept")
    public ResponseEntity<TripResponseDTO> acceptRide(
            @PathVariable Long tripId,
            @RequestParam Long driverId) {
        log.info("Request received for Driver ID: {} to accept Trip ID: {}", driverId, tripId);
        TripResponseDTO acceptedTrip = tripService.acceptTrip(tripId, driverId);
        return ResponseEntity.ok(acceptedTrip);
    }

    @PatchMapping("/{tripId}/start")
    public ResponseEntity<TripResponseDTO> startRide(
            @PathVariable Long tripId,
            @RequestParam String otp) {
        log.info("Request received to start Trip ID: {} with OTP: {}", tripId, otp);
        TripResponseDTO startedTrip = tripService.startTrip(tripId, otp);
        return ResponseEntity.ok(startedTrip);
    }

    @PatchMapping("/{tripId}/end")
    public ResponseEntity<TripResponseDTO> endRide(@PathVariable Long tripId) {
        log.info("Request received to end Trip ID: {}", tripId);
        TripResponseDTO completedTrip = tripService.endTrip(tripId);
        return ResponseEntity.ok(completedTrip);
    }

    // ==================== RATE LIMITER FALLBACK ====================

    // Triggered automatically when a rider sends more than 3 requests within 1 minute
    public ResponseEntity<TripResponseDTO> rateLimiterFallback(TripRequestDTO tripRequestDTO, Throwable throwable) {
        log.warn("Rate limit exceeded for Rider ID: {} trying to book a ride.", tripRequestDTO.getRiderId());

        // Return blank body with Clean HTTP Status 429 Too Many Requests
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}