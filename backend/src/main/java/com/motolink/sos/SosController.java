package com.motolink.sos;

import com.motolink.security.CurrentUser;
import com.motolink.sos.dto.MySosAlertResponse;
import com.motolink.sos.dto.ReceivedSosAlertResponse;
import com.motolink.sos.dto.SosRequest;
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
@RequestMapping("/api/sos")
public class SosController {

    private final SosService sosService;

    public SosController(SosService sosService) {
        this.sosService = sosService;
    }

    // ---------- Alerta mea ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MySosAlertResponse send(@AuthenticationPrincipal CurrentUser currentUser,
                                   @Valid @RequestBody SosRequest request) {
        return sosService.send(currentUser.getId(), request);
    }

    // 404 daca nu am o alerta activa
    @GetMapping("/active")
    public MySosAlertResponse getActive(@AuthenticationPrincipal CurrentUser currentUser) {
        return sosService.getActive(currentUser.getId());
    }

    @PostMapping("/{id}/close")
    public MySosAlertResponse close(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return sosService.close(currentUser.getId(), id);
    }

    // ---------- Alertele prietenilor ----------

    @GetMapping("/received")
    public List<ReceivedSosAlertResponse> getReceived(@AuthenticationPrincipal CurrentUser currentUser) {
        return sosService.getReceived(currentUser.getId());
    }

    @PostMapping("/{id}/seen")
    public ReceivedSosAlertResponse markSeen(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        return sosService.markSeen(currentUser.getId(), id);
    }
}
