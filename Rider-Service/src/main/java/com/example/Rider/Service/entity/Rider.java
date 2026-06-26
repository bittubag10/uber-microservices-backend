package com.example.Rider.Service.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "riders")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Rider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String phone;


    @Embedded
    private Address address;
}
