package com.example.Trip.Management.Service.repository;

import com.example.Trip.Management.Service.entity.Trip;
import com.example.Trip.Management.Service.enums.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip,Long> {
    boolean existsByDriverIdAndTripStatusIn(Long driverId, List<TripStatus> statuses);

    List<Trip> findByTripStatusIn(List<TripStatus> statuses);

    List<Trip> findByDriverId(Long driverId);

    List<Trip> findByRiderId(Long riderId);
}
