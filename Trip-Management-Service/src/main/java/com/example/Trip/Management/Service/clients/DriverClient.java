package com.example.Trip.Management.Service.clients;

import com.example.Trip.Management.Service.dto.DriverResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "DRIVER-SERVICE", path = "/driver")
public interface DriverClient {

    @GetMapping("/{id}")
    DriverResponseDTO getDriverProfile(@PathVariable("id") Long id);
}