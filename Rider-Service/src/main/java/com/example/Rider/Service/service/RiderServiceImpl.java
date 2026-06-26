package com.example.Rider.Service.service;

import com.example.Rider.Service.dto.RiderRegistrationDTO;
import com.example.Rider.Service.dto.RiderResponseDTO;
import com.example.Rider.Service.entity.Address;
import com.example.Rider.Service.entity.Rider;
import com.example.Rider.Service.repository.RiderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RiderServiceImpl implements RiderService{

    private final RiderRepository riderRepository;
    private final ModelMapper modelMapper;

    @Override
    public RiderResponseDTO createNewRider(RiderRegistrationDTO dto) {
        log.info("Registering a new rider: {}", dto);
        Rider rider = modelMapper.map(dto, Rider.class);
        Rider savedRider = riderRepository.save(rider);
        return modelMapper.map(savedRider, RiderResponseDTO.class);
    }

    @Override
    public RiderResponseDTO getRiderProfile(Long id) {
        log.info("Fetching rider profile for ID: {}", id);
        Rider rider = riderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rider not found with id: " + id));
        return modelMapper.map(rider, RiderResponseDTO.class);
    }

    @Override
    public RiderResponseDTO updateRiderProfile(Long id, RiderRegistrationDTO updateDTO) {
        log.info("Updating profile for rider ID: {}", id);
        Rider existingRider = riderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rider not found with id: " + id));

        existingRider.setName(updateDTO.getName());
        existingRider.setEmail(updateDTO.getEmail());
        existingRider.setPhone(updateDTO.getPhone());

        if (updateDTO.getAddress() != null) {
            if (existingRider.getAddress() == null) {
                existingRider.setAddress(new Address());
            }
            existingRider.getAddress().setStreet(updateDTO.getAddress().getStreet());
            existingRider.getAddress().setCity(updateDTO.getAddress().getCity());
            existingRider.getAddress().setState(updateDTO.getAddress().getState());
            existingRider.getAddress().setPinCode(updateDTO.getAddress().getPinCode());
        }

        Rider updatedRider = riderRepository.save(existingRider);
        return modelMapper.map(updatedRider, RiderResponseDTO.class);
    }

    @Override
    public List<RiderResponseDTO> getAllRiders() {
        log.info("Fetching all riders for Admin dashboard");
        return riderRepository.findAll().stream()
                .map(rider -> modelMapper.map(rider, RiderResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteRider(Long id) {
        log.info("Deleting rider with ID: {}", id);
        Rider rider = riderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rider not found with id: " + id));
        riderRepository.delete(rider);
    }
}
