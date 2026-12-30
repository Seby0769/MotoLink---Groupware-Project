package com.motolink.incident;

import com.motolink.incident.dto.IncidentRequest;
import com.motolink.incident.dto.IncidentResponse;
import com.motolink.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    // Incidentele nerezolvate din ultimele 7 zile
    @GetMapping
    public List<IncidentResponse> getActiveIncidents() {
        return incidentService.getActiveIncidents();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse report(@AuthenticationPrincipal CurrentUser currentUser,
                                   @Valid @RequestBody IncidentRequest request) {
        return incidentService.report(currentUser.getId(), request);
    }

    // Doar cel care a raportat incidentul (altfel 403)
    @PostMapping("/{id}/resolve")
    public IncidentResponse resolve(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return incidentService.resolve(currentUser.getId(), id);
    }
}
