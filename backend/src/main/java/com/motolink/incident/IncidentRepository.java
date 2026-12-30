package com.motolink.incident;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @EntityGraph(attributePaths = "reportedBy")
    List<Incident> findByResolvedAtIsNullAndCreatedAtAfterOrderByIdDesc(Instant since);
}
