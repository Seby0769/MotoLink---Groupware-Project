package com.motolink.emergency;

import com.motolink.emergency.dto.EmergencyContactRequest;
import com.motolink.emergency.dto.EmergencyContactResponse;
import com.motolink.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/emergency-contacts")
public class EmergencyContactController {

    private final EmergencyContactService contactService;

    public EmergencyContactController(EmergencyContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public List<EmergencyContactResponse> getContacts(@AuthenticationPrincipal CurrentUser currentUser) {
        return contactService.getContacts(currentUser.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmergencyContactResponse addContact(@AuthenticationPrincipal CurrentUser currentUser,
                                               @Valid @RequestBody EmergencyContactRequest request) {
        return contactService.addContact(currentUser.getId(), request);
    }

    @PutMapping("/{id}")
    public EmergencyContactResponse updateContact(@AuthenticationPrincipal CurrentUser currentUser,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody EmergencyContactRequest request) {
        return contactService.updateContact(currentUser.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteContact(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        contactService.deleteContact(currentUser.getId(), id);
    }
}
