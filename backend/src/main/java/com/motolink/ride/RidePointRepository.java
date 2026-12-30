package com.motolink.ride;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RidePointRepository extends JpaRepository<RidePoint, Long> {

    List<RidePoint> findByRideIdOrderById(Long rideId);
}
