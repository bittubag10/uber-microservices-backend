package com.example.Driver.Service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drivers")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(name = "license_number", unique = true, nullable = false)
    private String licenseNumber;

    @Column(name = "is_online")
    private Boolean isOnline = false; // By default offline

    @Column(name = "is_verified")
    private Boolean isVerified = false; // By default admin se unverified

    // 1. Embedded Address (No separate table, columns will sit in drivers table)
    @Embedded
    private Address address;

    // 2. One-to-One Relationship with Vehicle (Creates a foreign key 'vehicle_id' in drivers table)
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id")
    private Vehicle vehicle;
}
