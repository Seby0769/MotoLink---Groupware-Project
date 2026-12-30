package com.motolink.emergency;

import com.motolink.common.TextUtils;
import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.emergency.dto.EmergencyContactRequest;
import com.motolink.emergency.dto.EmergencyContactResponse;
import com.motolink.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmergencyContactService {

    private static final int MAX_CONTACTS = 5;

    private final EmergencyContactRepository contactRepository;
    private final UserRepository userRepository;

    public EmergencyContactService(EmergencyContactRepository contactRepository, UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    // Folosita si de SOS, ca frontend-ul sa poata suna sau trimite SMS contactelor
    @Transactional(readOnly = true)
    public List<EmergencyContactResponse> getContacts(Long userId) {
        return contactRepository.findByUserIdOrderById(userId).stream()
                .map(EmergencyContactService::toResponse)
                .toList();
    }

    @Transactional
    public EmergencyContactResponse addContact(Long userId, EmergencyContactRequest request) {
        if (contactRepository.countByUserId(userId) >= MAX_CONTACTS) {
            throw new ConflictException("Poti avea cel mult " + MAX_CONTACTS + " contacte de urgenta");
        }
        EmergencyContact contact = new EmergencyContact(userRepository.getReferenceById(userId));
        applyRequest(contact, request);
        return toResponse(contactRepository.save(contact));
    }

    @Transactional
    public EmergencyContactResponse updateContact(Long userId, Long contactId, EmergencyContactRequest request) {
        EmergencyContact contact = findContact(userId, contactId);
        applyRequest(contact, request);
        return toResponse(contact);
    }

    @Transactional
    public void deleteContact(Long userId, Long contactId) {
        contactRepository.delete(findContact(userId, contactId));
    }

    // Cautam dupa id SI user: contactele altcuiva dau 404
    private EmergencyContact findContact(Long userId, Long contactId) {
        return contactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new NotFoundException("Contactul nu exista"));
    }

    private static void applyRequest(EmergencyContact contact, EmergencyContactRequest request) {
        contact.setName(TextUtils.clean(request.getName()));
        contact.setPhone(TextUtils.clean(request.getPhone()));
        contact.setRelation(TextUtils.clean(request.getRelation()));
    }

    private static EmergencyContactResponse toResponse(EmergencyContact contact) {
        return new EmergencyContactResponse(contact.getId(), contact.getName(), contact.getPhone(),
                contact.getRelation());
    }
}
