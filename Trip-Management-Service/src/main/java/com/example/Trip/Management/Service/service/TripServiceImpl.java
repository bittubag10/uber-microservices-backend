package com.example.Trip.Management.Service.service;

import com.example.Trip.Management.Service.clients.DriverClient;
import com.example.Trip.Management.Service.clients.RiderClient;
import com.example.Trip.Management.Service.dto.DriverResponseDTO;
import com.example.Trip.Management.Service.dto.RiderResponseDTO;
import com.example.Trip.Management.Service.dto.TripRequestDTO;
import com.example.Trip.Management.Service.dto.TripResponseDTO;
import com.example.Trip.Management.Service.entity.Trip;
import com.example.Trip.Management.Service.enums.TripStatus;
import com.example.Trip.Management.Service.repository.TripRepository;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final RiderClient riderClient;
    private final DriverClient driverClient;
    private final ModelMapper modelMapper;

    @Override
    @CircuitBreaker(name = "riderServiceBreaker", fallbackMethod = "riderFallback")
    @Retry(name = "riderRetry")
    public TripResponseDTO requestNewTrip(TripRequestDTO dto) {
        log.info("Processing new trip request for Rider ID: {}", dto.getRiderId());

        // OpenFeign call without try-catch to allow Resilience4j interception
        RiderResponseDTO rider = riderClient.getRiderProfile(dto.getRiderId());
        log.info("Rider validated successfully via OpenFeign: {}", rider.getName());

        Trip trip = new Trip();
        trip.setRiderId(dto.getRiderId());
        trip.setPickupLocation(dto.getPickupLocation());
        trip.setDropLocation(dto.getDropLocation());

        trip.setFare(150.00);
        trip.setOtp(generateRandomOTP());
        trip.setTripStatus(TripStatus.REQUESTED);
        trip.setRequestedAt(LocalDateTime.now());

        Trip savedTrip = tripRepository.save(trip);
        log.info("Trip request saved successfully in DB with ID: {}", savedTrip.getId());

        return modelMapper.map(savedTrip, TripResponseDTO.class);
    }

    @Override
    @CircuitBreaker(name = "driverServiceBreaker", fallbackMethod = "driverFallback")
    @Retry(name = "driverRetry")
    public TripResponseDTO acceptTrip(Long tripId, Long driverId) {
        log.info("Driver ID: {} is trying to accept Trip ID: {}", driverId, tripId);

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        if (trip.getTripStatus() != TripStatus.REQUESTED) {
            throw new RuntimeException("Trip cannot be accepted! Current status is: " + trip.getTripStatus());
        }

        // OpenFeign call directly exposed to Resilience4j annotations
        DriverResponseDTO driver = driverClient.getDriverProfile(driverId);
        log.info("Driver validated via OpenFeign: {}", driver.getName());

        if (!driver.getIsVerified()) {
            throw new RuntimeException("Driver account is not verified by Admin yet!");
        }
        if (!driver.getIsOnline()) {
            throw new RuntimeException("Driver is offline! Go online first to accept trips.");
        }

        boolean isDriverBusy = tripRepository.existsByDriverIdAndTripStatusIn(
                driverId,
                Arrays.asList(TripStatus.ACCEPTED, TripStatus.IN_TRANSIT)
        );

        if (isDriverBusy) {
            log.warn("Driver ID: {} is already on another active ride!", driverId);
            throw new RuntimeException("Access Denied: Cannot accept a new ride until the current active ride is COMPLETED!");
        }

        trip.setDriverId(driverId);
        trip.setTripStatus(TripStatus.ACCEPTED);

        Trip updatedTrip = tripRepository.save(trip);
        log.info("Trip ID: {} successfully accepted by Driver ID: {}", tripId, driverId);

        return modelMapper.map(updatedTrip, TripResponseDTO.class);
    }

    // ==================== PROFESSIONAL ENGLISH FALLBACK METHODS ====================

    // Fallback for requestNewTrip
    public TripResponseDTO riderFallback(TripRequestDTO dto, Throwable throwable) {
        log.error("Rider-Service communication failed after retries. Entering fallback. Root cause: {}", throwable.getMessage());

        TripResponseDTO fallbackDto = new TripResponseDTO();
        fallbackDto.setTripStatus(TripStatus.CANCELLED);
        // Clean professional English instruction message
        fallbackDto.setPickupLocation("Rider validation system is temporarily unavailable. Please try again in a few moments.");
        return fallbackDto;
    }

    // Fallback for acceptTrip
    public TripResponseDTO driverFallback(Long tripId, Long driverId, Throwable throwable) {
        log.error("Driver-Service communication failed after retries. Entering fallback. Root cause: {}", throwable.getMessage());

        TripResponseDTO fallbackDto = new TripResponseDTO();
        fallbackDto.setId(tripId);
        fallbackDto.setTripStatus(TripStatus.REQUESTED); // Keeps the trip available for other drivers later
        return fallbackDto;
    }

    // ==================== CORE TRIP LIFECYCLE & ADMIN LOGIC ====================

    @Override
    public TripResponseDTO startTrip(Long tripId, String otp) {
        log.info("Attempting to start Trip ID: {} with OTP: {}", tripId, otp);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        if (trip.getTripStatus() != TripStatus.ACCEPTED) {
            throw new RuntimeException("Trip cannot be started! Current status is: " + trip.getTripStatus());
        }
        if (!trip.getOtp().equals(otp)) {
            log.warn("Invalid OTP entered for Trip ID: {}. Expected: {}, Provided: {}", tripId, trip.getOtp(), otp);
            throw new RuntimeException("Invalid OTP! Trip cannot be started.");
        }

        trip.setTripStatus(TripStatus.IN_TRANSIT);
        trip.setStartedAt(LocalDateTime.now());
        return modelMapper.map(tripRepository.save(trip), TripResponseDTO.class);
    }

    @Override
    public TripResponseDTO endTrip(Long tripId) {
        log.info("Processing request to end Trip ID: {}", tripId);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        if (trip.getTripStatus() != TripStatus.IN_TRANSIT) {
            throw new RuntimeException("Trip cannot be ended! Current status is: " + trip.getTripStatus());
        }

        trip.setTripStatus(TripStatus.COMPLETED);
        trip.setEndedAt(LocalDateTime.now());
        return modelMapper.map(tripRepository.save(trip), TripResponseDTO.class);
    }

    @Override
    public List<TripResponseDTO> getAllActiveTrips() {
        log.info("Fetching all active trips for Admin dashboard");
        return tripRepository.findByTripStatusIn(Arrays.asList(TripStatus.ACCEPTED, TripStatus.IN_TRANSIT)).stream()
                .map(t -> modelMapper.map(t, TripResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<TripResponseDTO> getDriverTripHistory(Long driverId) {
        log.info("Fetching trip history for Driver ID: {}", driverId);
        return tripRepository.findByDriverId(driverId).stream()
                .map(t -> modelMapper.map(t, TripResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<TripResponseDTO> getRiderTripHistory(Long riderId) {
        log.info("Fetching trip history for Rider ID: {}", riderId);
        return tripRepository.findByRiderId(riderId).stream()
                .map(t -> modelMapper.map(t, TripResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void forceCancelTrip(Long tripId) {
        log.info("Admin initiating force cancel for Trip ID: {}", tripId);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));

        if (trip.getTripStatus() == TripStatus.COMPLETED || trip.getTripStatus() == TripStatus.CANCELLED) {
            throw new RuntimeException("Trip cannot be cancelled because it is already " + trip.getTripStatus());
        }
        trip.setTripStatus(TripStatus.CANCELLED);
        tripRepository.save(trip);
        log.info("Trip ID: {} has been force-cancelled by Admin.", tripId);
    }

    private String generateRandomOTP() {
        Random random = new Random();
        return String.valueOf(1000 + random.nextInt(9000));
    }
}