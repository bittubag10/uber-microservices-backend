package com.example.Trip.Management.Service.service;

import com.example.Trip.Management.Service.dto.TripRequestDTO;
import com.example.Trip.Management.Service.dto.TripResponseDTO;

import java.util.List;

public interface TripService {

    TripResponseDTO requestNewTrip(TripRequestDTO tripRequestDTO);

    TripResponseDTO acceptTrip(Long tripId, Long driverId);

    TripResponseDTO startTrip(Long tripId, String otp);

    TripResponseDTO endTrip(Long tripId);

    List<TripResponseDTO> getAllActiveTrips();

    List<TripResponseDTO> getDriverTripHistory(Long driverId);

    List<TripResponseDTO> getRiderTripHistory(Long riderId);

    void forceCancelTrip(Long tripId);
}
