package com.example.Trip.Management.Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TripManagementServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TripManagementServiceApplication.class, args);
	}

}
