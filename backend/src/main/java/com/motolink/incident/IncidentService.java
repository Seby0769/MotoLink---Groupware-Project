package com.motolink.incident;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.NotFoundException;
import com.motolink.incident.dto.IncidentRequest;
import com.motolink.incident.dto.IncidentResponse;
import com.motolink.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class IncidentService {

    // Dupa atat timp un incident nerezolvat nu mai apare pe harta
    private static final Duration MAX_AGE = Duration.ofDays(7);

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;

    public IncidentService(IncidentRepository incidentRepository, UserRepository userRepository) {
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getActiveIncidents() {
        return incidentRepository
                .findByResolvedAtIsNullAndCreatedAtAfterOrderByIdDesc(Instant.now().minus(MAX_AGE)).stream()
                .map(IncidentService::toResponse)
                .toList();
    }

    @Transactional
    public IncidentResponse report(Long userId, IncidentRequest request) {
        Incident incident = new Incident(userRepository.getReferenceById(userId), request.getType(),
                TextUtils.clean(request.getDescription()), request.getLatitude(), request.getLongitude());
        return toResponse(incidentRepository.save(incident));
    }

    @Transactional
    public IncidentResponse resolve(Long userId, Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Incidentul nu exista"));
        if (!incident.getReportedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Nu este incidentul tau");
        }
        incident.resolve();
        return toResponse(incident);
    }

    private static IncidentResponse toResponse(Incident incident) {
        return new IncidentResponse(incident.getId(), incident.getType(), incident.getDescription(),
                incident.getLatitude(), incident.getLongitude(), incident.getReportedBy().getUsername(),
                incident.getCreatedAt(), incident.getResolvedAt());
    }
}
