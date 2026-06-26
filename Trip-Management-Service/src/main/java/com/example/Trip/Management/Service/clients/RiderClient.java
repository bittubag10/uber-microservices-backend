package com.example.Trip.Management.Service.clients;

import com.example.Trip.Management.Service.dto.RiderResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "RIDER-SERVICE", path = "/rider")
public interface RiderClient {

    @GetMapping("/{id}")
    RiderResponseDTO getRiderProfile(@PathVariable("id") Long id);
}