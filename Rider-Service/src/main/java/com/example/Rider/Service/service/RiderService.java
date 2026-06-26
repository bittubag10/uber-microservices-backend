package com.example.Rider.Service.service;

import com.example.Rider.Service.dto.RiderRegistrationDTO;
import com.example.Rider.Service.dto.RiderResponseDTO;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface RiderService {
    RiderResponseDTO createNewRider(RiderRegistrationDTO registrationDTO);

    @Nullable RiderResponseDTO getRiderProfile(Long id);

    @Nullable RiderResponseDTO updateRiderProfile(Long id, RiderRegistrationDTO updateDTO);

    void deleteRider(Long id);

    @Nullable List<RiderResponseDTO> getAllRiders();
}
