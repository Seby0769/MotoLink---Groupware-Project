package com.motolink.emergency;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {

    List<EmergencyContact> findByUserIdOrderById(Long userId);

    Optional<EmergencyContact> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
