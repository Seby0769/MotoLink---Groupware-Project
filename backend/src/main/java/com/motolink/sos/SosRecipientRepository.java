package com.motolink.sos;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SosRecipientRepository extends JpaRepository<SosRecipient, Long> {

    @EntityGraph(attributePaths = "user")
    List<SosRecipient> findByAlertIdOrderById(Long alertId);

    Optional<SosRecipient> findByAlertIdAndUserId(Long alertId, Long userId);

    // Alertele active ale prietenilor, primite de mine
    @EntityGraph(attributePaths = {"alert", "alert.user"})
    List<SosRecipient> findByUserIdAndAlertClosedAtIsNullOrderByIdDesc(Long userId);
}
