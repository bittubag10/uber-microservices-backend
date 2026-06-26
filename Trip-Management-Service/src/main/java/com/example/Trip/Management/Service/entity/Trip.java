package com.example.Trip.Management.Service.entity;
import com.example.Trip.Management.Service.enums.TripStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Doosri microservices ki sirf IDs store karenge
    @Column(name = "rider_id", nullable = false)
    private Long riderId;

    @Column(name = "driver_id")
    private Long driverId; // Shuruat me yeh null rahega jab tak koi accept na kare

    // Locations
    @Column(name = "pickup_location", nullable = false)
    private String pickupLocation;

    @Column(name = "drop_location", nullable = false)
    private String dropLocation;

    // Fare aur Timing details
    private Double fare;

    @Column(name = "otp")
    private String otp; // Ride start karne ke liye secure OTP

    // Trip Status Lifecycle
    @Enumerated(EnumType.STRING)
    @Column(name = "trip_status")
    private TripStatus tripStatus = TripStatus.REQUESTED; // Default state

    // Timestamps
    @Column(name = "requested_at")
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
