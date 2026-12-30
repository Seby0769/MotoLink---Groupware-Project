package com.motolink.ride;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {

    Optional<Ride> findByUserIdAndEndedAtIsNull(Long userId);

    // Cursele active ale mai multor useri (prietenii mei)
    @EntityGraph(attributePaths = "user")
    List<Ride> findByUserIdInAndEndedAtIsNull(Collection<Long> userIds);

    List<Ride> findByUserIdAndEndedAtIsNotNullOrderByIdDesc(Long userId);

    Optional<Ride> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndEndedAtIsNotNull(Long userId);

    @Query("select coalesce(sum(r.distanceMeters), 0) from Ride r where r.user.id = :userId and r.endedAt is not null")
    double sumDistanceMeters(@Param("userId") Long userId);
}
