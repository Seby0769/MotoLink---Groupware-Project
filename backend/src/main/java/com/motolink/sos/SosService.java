package com.motolink.sos;

import com.motolink.common.exception.NotFoundException;
import com.motolink.emergency.EmergencyContactService;
import com.motolink.friend.FriendService;
import com.motolink.notification.NotificationService;
import com.motolink.sos.dto.MySosAlertResponse;
import com.motolink.sos.dto.ReceivedSosAlertResponse;
import com.motolink.sos.dto.SosRecipientResponse;
import com.motolink.sos.dto.SosRequest;
import com.motolink.user.User;
import com.motolink.user.UserRepository;
import com.motolink.user.dto.UserSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SosService {

    private static final String SOS_CHANNEL = "/queue/sos";
    private static final String SOS_STATUS_CHANNEL = "/queue/sos-status";

    private final SosAlertRepository alertRepository;
    private final SosRecipientRepository recipientRepository;
    private final UserRepository userRepository;
    private final FriendService friendService;
    private final EmergencyContactService contactService;
    private final NotificationService notificationService;

    public SosService(SosAlertRepository alertRepository, SosRecipientRepository recipientRepository,
                      UserRepository userRepository, FriendService friendService,
                      EmergencyContactService contactService, NotificationService notificationService) {
        this.alertRepository = alertRepository;
        this.recipientRepository = recipientRepository;
        this.userRepository = userRepository;
        this.friendService = friendService;
        this.contactService = contactService;
        this.notificationService = notificationService;
    }

    // ---------- Alerta mea ----------

    // Daca exista deja o alerta activa, o actualizam si anuntam din nou. Astfel telefonul poate
    // reincerca trimiterea fara sa creeze alerte duble.
    @Transactional
    public MySosAlertResponse send(Long userId, SosRequest request) {
        User user = lockUser(userId);
        SosAlert alert = alertRepository.findByUserIdAndClosedAtIsNull(userId)
                .orElseGet(() -> new SosAlert(user));
        alert.update(request.getType(), request.getLatitude(), request.getLongitude());
        alertRepository.save(alert);

        Set<Long> alreadyAdded = recipientRepository.findByAlertIdOrderById(alert.getId()).stream()
                .map(recipient -> recipient.getUser().getId())
                .collect(Collectors.toSet());
        for (User friend : friendService.findFriends(userId)) {
            if (!alreadyAdded.contains(friend.getId())) {
                recipientRepository.save(new SosRecipient(alert, friend));
            }
        }
        notifyRecipients(alert);
        return toMyAlert(alert);
    }

    @Transactional(readOnly = true)
    public MySosAlertResponse getActive(Long userId) {
        return toMyAlert(alertRepository.findByUserIdAndClosedAtIsNull(userId)
                .orElseThrow(() -> new NotFoundException("Nu ai o alerta SOS activa")));
    }

    // "Sunt bine - inchide alerta"
    @Transactional
    public MySosAlertResponse close(Long userId, Long alertId) {
        lockUser(userId);
        SosAlert alert = alertRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new NotFoundException("Alerta nu exista"));
        if (alert.isActive()) {
            alert.close();
            notifyRecipients(alert);
        }
        return toMyAlert(alert);
    }

    // ---------- Alertele prietenilor ----------

    @Transactional(readOnly = true)
    public List<ReceivedSosAlertResponse> getReceived(Long userId) {
        return recipientRepository.findByUserIdAndAlertClosedAtIsNullOrderByIdDesc(userId).stream()
                .map(SosService::toReceivedAlert)
                .toList();
    }

    @Transactional
    public ReceivedSosAlertResponse markSeen(Long userId, Long alertId) {
        SosRecipient recipient = recipientRepository.findByAlertIdAndUserId(alertId, userId)
                .orElseThrow(() -> new NotFoundException("Alerta nu exista"));
        recipient.markSeen();
        SosAlert alert = recipient.getAlert();
        notificationService.sendAfterCommit(List.of(alert.getUser()), SOS_STATUS_CHANNEL, toMyAlert(alert));
        return toReceivedAlert(recipient);
    }

    // ---------- Metode ajutatoare ----------

    // Cererile aceluiasi user se executa pe rand (vezi UserRepository.findByIdForUpdate)
    private User lockUser(Long userId) {
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new NotFoundException("Userul nu exista"));
    }

    private void notifyRecipients(SosAlert alert) {
        for (SosRecipient recipient : recipientRepository.findByAlertIdOrderById(alert.getId())) {
            notificationService.sendAfterCommit(List.of(recipient.getUser()), SOS_CHANNEL,
                    toReceivedAlert(recipient));
        }
    }

    private MySosAlertResponse toMyAlert(SosAlert alert) {
        List<SosRecipientResponse> recipients = recipientRepository.findByAlertIdOrderById(alert.getId()).stream()
                .map(recipient -> new SosRecipientResponse(
                        UserSummaryResponse.from(recipient.getUser()), recipient.getSeenAt()))
                .toList();
        return new MySosAlertResponse(alert.getId(), alert.getType(), alert.getLatitude(), alert.getLongitude(),
                alert.isActive(), alert.getCreatedAt(), alert.getClosedAt(), recipients,
                contactService.getContacts(alert.getUser().getId()));
    }

    private static ReceivedSosAlertResponse toReceivedAlert(SosRecipient recipient) {
        SosAlert alert = recipient.getAlert();
        return new ReceivedSosAlertResponse(alert.getId(), UserSummaryResponse.from(alert.getUser()),
                alert.getType(), alert.getLatitude(), alert.getLongitude(), alert.isActive(),
                alert.getCreatedAt(), alert.getClosedAt(), recipient.getSeenAt());
    }
}
