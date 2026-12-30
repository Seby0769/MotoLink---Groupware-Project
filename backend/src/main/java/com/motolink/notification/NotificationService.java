package com.motolink.notification;

import com.motolink.user.User;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Collection;
import java.util.List;

// Trimite mesaje prin WebSocket catre userii conectati. Cine nu e conectat nu primeste nimic
// si afla starea curenta prin REST, cand deschide aplicatia.
@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Mesajul pleaca abia dupa ce datele sunt salvate definitiv (commit). Altfel, prietenii
    // ar putea primi o alerta care nu exista in baza de date.
    public void sendAfterCommit(Collection<User> users, String destination, Object payload) {
        List<String> usernames = users.stream().map(User::getUsername).toList();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (String username : usernames) {
                    messagingTemplate.convertAndSendToUser(username, destination, payload);
                }
            }
        });
    }
}
